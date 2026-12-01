import 'dart:async';
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:url_launcher/url_launcher.dart';
import 'package:video_player/video_player.dart';
import '../auth/auth_provider.dart';
import '../theme/app_theme.dart';

class VideoPlayerScreen extends StatefulWidget {
  final int contentId;
  final int? episodeId;
  final String title;
  final String signedStreamUrl;
  final String streamTokenId;
  final int resumeSeconds;
  final String maxResolution;
  final List<dynamic> subtitles;
  final List<dynamic> audioTracks;

  const VideoPlayerScreen({
    super.key,
    required this.contentId,
    this.episodeId,
    required this.title,
    required this.signedStreamUrl,
    required this.streamTokenId,
    required this.resumeSeconds,
    required this.maxResolution,
    required this.subtitles,
    required this.audioTracks,
  });

  @override
  State<VideoPlayerScreen> createState() => _VideoPlayerScreenState();
}

class _VideoPlayerScreenState extends State<VideoPlayerScreen> {
  VideoPlayerController? _controller;
  bool _initializing = true;
  String? _playerError;
  double _speed = 1.0;
  double _volume = 1.0;
  String _selectedQuality = 'Auto';
  String? _selectedSubtitle;
  String? _selectedAudio;
  Timer? _heartbeatTimer;
  Timer? _progressTimer;
  final Stopwatch _startTimer = Stopwatch();

  @override
  void initState() {
    super.initState();
    _selectedQuality = widget.maxResolution;
    if (widget.subtitles.isNotEmpty) {
      _selectedSubtitle = widget.subtitles.first['languageName']?.toString();
    }
    if (widget.audioTracks.isNotEmpty) {
      _selectedAudio = widget.audioTracks.first['languageName']?.toString();
    }
    _initPlayer();
    _startTimers();
  }

  Future<void> _initPlayer() async {
    _startTimer.start();
    if (widget.signedStreamUrl.isEmpty) {
      setState(() {
        _initializing = false;
        _playerError = 'No stream URL is attached to this title yet.';
      });
      return;
    }
    try {
      final ctrl = VideoPlayerController.networkUrl(Uri.parse(widget.signedStreamUrl));
      _controller = ctrl;
      await ctrl.initialize();
      if (widget.resumeSeconds > 0) {
        await ctrl.seekTo(Duration(seconds: widget.resumeSeconds));
      }
      await ctrl.play();
      _startTimer.stop();
      _sendTelemetry(startTimeMs: _startTimer.elapsedMilliseconds);
      if (mounted) {
        setState(() => _initializing = false);
      }
    } catch (e) {
      _startTimer.stop();
      _sendTelemetry(errorCode: 'PLAYER_INIT_UNSUPPORTED');
      if (mounted) {
        setState(() {
          _initializing = false;
          _playerError = 'Native decoder unavailable for this codec/platform ($e). You can open the signed stream URL externally.';
        });
      }
    }
  }

  void _startTimers() {
    final auth = context.read<AuthProvider>();
    _heartbeatTimer = Timer.periodic(const Duration(seconds: 30), (_) async {
      try {
        await auth.api.post('/api/v1/streaming/heartbeat/${widget.streamTokenId}');
      } catch (_) {}
    });
    _progressTimer = Timer.periodic(const Duration(seconds: 15), (_) => _syncProgress(15));
  }

  Future<void> _syncProgress(int deltaSeconds) async {
    final auth = context.read<AuthProvider>();
    final pos = _controller?.value.position.inSeconds ?? widget.resumeSeconds;
    final dur = _controller?.value.duration.inSeconds ?? 0;
    try {
      await auth.api.post('/api/v1/streaming/progress', {
        'contentTitleId': widget.contentId,
        'episodeId': widget.episodeId,
        'profileId': auth.activeProfileId,
        'positionSeconds': pos,
        'durationSeconds': dur,
        'deltaWatchedSeconds': deltaSeconds,
      });
    } catch (_) {}
  }

  Future<void> _sendTelemetry({int? startTimeMs, String? errorCode}) async {
    final auth = context.read<AuthProvider>();
    try {
      await auth.api.post('/api/v1/streaming/telemetry', {
        'contentTitleId': widget.contentId,
        'startTimeMs': startTimeMs,
        'rebufferMs': 0,
        'bitrateKbps': 2800,
        'resolution': _selectedQuality,
        'errorCode': errorCode,
        'countryCode': 'IN',
      });
    } catch (_) {}
  }

  @override
  void dispose() {
    _heartbeatTimer?.cancel();
    _progressTimer?.cancel();
    _syncProgress(5);
    context.read<AuthProvider>().api.post('/api/v1/streaming/stop/${widget.streamTokenId}').catchError((_) {});
    _controller?.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final ctrl = _controller;
    return Scaffold(
      appBar: AppBar(
        title: Text(widget.title),
        actions: [
          Padding(
            padding: const EdgeInsets.only(right: 12),
            child: Center(
              child: Chip(
                label: Text(_selectedQuality),
                backgroundColor: AppTheme.surfaceElevated,
              ),
            ),
          ),
        ],
      ),
      body: Column(
        children: [
          Expanded(
            child: Container(
              color: Colors.black,
              width: double.infinity,
              child: _initializing
                  ? const Center(child: CircularProgressIndicator())
                  : _playerError != null
                      ? Center(
                          child: Padding(
                            padding: const EdgeInsets.all(24),
                            child: Column(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                const Icon(Icons.play_circle_outline, size: 64, color: AppTheme.secondary),
                                const SizedBox(height: 12),
                                Text(_playerError!, textAlign: TextAlign.center),
                                const SizedBox(height: 12),
                                SelectableText(
                                  widget.signedStreamUrl,
                                  style: const TextStyle(color: AppTheme.textSecondary, fontSize: 12),
                                ),
                                const SizedBox(height: 12),
                                ElevatedButton.icon(
                                  onPressed: () => launchUrl(Uri.parse(widget.signedStreamUrl)),
                                  icon: const Icon(Icons.open_in_new),
                                  label: const Text('Open Signed Stream'),
                                ),
                              ],
                            ),
                          ),
                        )
                      : ctrl != null && ctrl.value.isInitialized
                          ? Center(
                              child: AspectRatio(
                                aspectRatio: ctrl.value.aspectRatio,
                                child: VideoPlayer(ctrl),
                              ),
                            )
                          : const SizedBox.shrink(),
            ),
          ),
          Container(
            color: AppTheme.surface,
            padding: const EdgeInsets.all(14),
            child: Column(
              children: [
                if (ctrl != null && ctrl.value.isInitialized)
                  ValueListenableBuilder(
                    valueListenable: ctrl,
                    builder: (_, VideoPlayerValue val, _) {
                      final total = val.duration.inSeconds.toDouble().clamp(1.0, double.infinity);
                      final pos = val.position.inSeconds.toDouble().clamp(0.0, total);
                      return Column(
                        children: [
                          Slider(
                            value: pos,
                            max: total,
                            onChanged: (v) => ctrl.seekTo(Duration(seconds: v.toInt())),
                          ),
                          Row(
                            mainAxisAlignment: MainAxisAlignment.spaceBetween,
                            children: [
                              Text('${_fmt(val.position)} / ${_fmt(val.duration)}',
                                  style: const TextStyle(fontSize: 12, color: AppTheme.textSecondary)),
                              Row(
                                children: [
                                  IconButton(
                                    icon: Icon(val.isPlaying ? Icons.pause : Icons.play_arrow),
                                    onPressed: () => val.isPlaying ? ctrl.pause() : ctrl.play(),
                                  ),
                                  const Icon(Icons.volume_up, size: 18),
                                  SizedBox(
                                    width: 90,
                                    child: Slider(
                                      value: _volume,
                                      onChanged: (v) {
                                        setState(() => _volume = v);
                                        ctrl.setVolume(v);
                                      },
                                    ),
                                  ),
                                ],
                              ),
                            ],
                          ),
                        ],
                      );
                    },
                  ),
                Wrap(
                  spacing: 12,
                  runSpacing: 8,
                  crossAxisAlignment: WrapCrossAlignment.center,
                  children: [
                    DropdownButton<double>(
                      value: _speed,
                      items: [0.75, 1.0, 1.25, 1.5, 2.0]
                          .map((s) => DropdownMenuItem(value: s, child: Text('${s}x Speed')))
                          .toList(),
                      onChanged: (v) {
                        if (v == null) return;
                        setState(() => _speed = v);
                        ctrl?.setPlaybackSpeed(v);
                      },
                    ),
                    DropdownButton<String>(
                      value: _selectedQuality,
                      items: ['Auto', 'SD', 'HD', 'FULL_HD', 'UHD_4K']
                          .map((q) => DropdownMenuItem(value: q, child: Text('Quality: $q')))
                          .toList(),
                      onChanged: (v) {
                        if (v != null) setState(() => _selectedQuality = v);
                      },
                    ),
                    if (widget.subtitles.isNotEmpty)
                      DropdownButton<String>(
                        value: _selectedSubtitle,
                        hint: const Text('Subtitles'),
                        items: widget.subtitles
                            .map((s) => DropdownMenuItem<String>(
                                  value: s['languageName']?.toString(),
                                  child: Text('Sub: ${s['languageName']}'),
                                ))
                            .toList(),
                        onChanged: (v) => setState(() => _selectedSubtitle = v),
                      ),
                    if (widget.audioTracks.isNotEmpty)
                      DropdownButton<String>(
                        value: _selectedAudio,
                        hint: const Text('Audio'),
                        items: widget.audioTracks
                            .map((a) => DropdownMenuItem<String>(
                                  value: a['languageName']?.toString(),
                                  child: Text('Audio: ${a['languageName']}'),
                                ))
                            .toList(),
                        onChanged: (v) => setState(() => _selectedAudio = v),
                      ),
                  ],
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  String _fmt(Duration d) {
    final m = d.inMinutes.remainder(60).toString().padLeft(2, '0');
    final s = d.inSeconds.remainder(60).toString().padLeft(2, '0');
    return d.inHours > 0 ? '${d.inHours}:$m:$s' : '$m:$s';
  }
}
