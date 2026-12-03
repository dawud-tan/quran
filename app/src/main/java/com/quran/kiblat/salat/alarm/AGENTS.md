# Prayer alarm scheduling and playback

## Scheduling and compatibility

- Keep at most one pending alarm. `PenjadwalAdzan.cekJadwal` takes the next enabled prayer today or
  tomorrow. A prayer more than 10 minutes away is scheduled through `setAlarmClock` →
  `SiaranSepuluhMenitLalu` → `Servis10Menit`. Once within 10 minutes it schedules the adzan itself
  through `SiaranNotifikasiAdzan` → `ServisAdzan`. Cancel pending alarms when nothing is enabled.
- The two alarm pending intents both use request code 1 and differ by receiver component. When
  arming one, explicitly cancel the other. Keep both receiver subclasses of `SiaranAlarm` and their
  service class names stable for already scheduled alarms. The extras `PenjadwalAdzan.EKSTRA_*` use
  the existing names `nama`, `waktu` and `lokasi`. Keep those names for pending alarms on existing
  installs.
- Keep the two stop pending intents on the same `SiaranMatikan` receiver with distinct actions.
  `SiaranSehabisNyala` re-arms inline on `BOOT_COMPLETED`, `MY_PACKAGE_REPLACED` and
  `SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED`. Use the cached location and `cekJadwal`. The
  former expedited WorkManager path crashed on API 29–30 when it lacked foreground info.
- Pasang alarm sebelum mencari alamat luring. Baca tembolok `alamat_luring` saat alarm berbunyi.
  Ikuti panduan pencarian alamat
  in [app/src/main/AGENTS.md](../../../../../../AGENTS.md).
- Both services re-arm through `PenjadwalAdzan.segarkanJadwal(this, true)` in `onDestroy`. For the
  unbounded non-subuh reminder, also re-arm when playback starts so the chain survives a service
  kill.

## Service and audio behavior

- Keep both services `mediaPlayback`-only. Background alarm starts with the `location` service type
  can throw on Android 14+ without background location. A cached location lookup needs no location
  service type.
- `PembantuServis` owns shared `USAGE_ALARM` MediaPlayer, framework MediaSession, DND-bypass
  channel, notification and the full-screen intent to `AktivitasDering`. Keep fixed, distinct
  MediaSession tags because the two services can overlap.
- On Android 17, background playback and `setStreamVolume` require a suitable non-short foreground
  service. With target API 37, the while-in-use requirement is waived for `USAGE_ALARM` when
  exact-alarm permission is granted. Raise the alarm stream to max and prepare playback after
  `startForeground`. Restore the previous alarm volume before leaving foreground. By `onDestroy`
  volume changes can be ignored.
- The non-subuh reminder uses `NadaT3.TANPA_BATAS` and runs until stopped. If
  `Izin.notifikasiTampil` is false because permission is denied or the channel is blocked, cap it at
  45 four-second cycles (3 minutes), since stop controls and full-screen intent are unavailable.
- For subuh, play one native tone cycle, then tarhim through MediaPlayer. Completion and playback
  errors stop the service so the chain advances. `ServisAdzan` uses the same path for adzan. Keep
  the reminder alive across task removal while T3 is active, tarhim is pending, or the player is
  preparing or playing.
- The full-screen button, the notification's “Matikan” action and notification swipe must all reach
  `Servis10Menit.matikan()`, which delivers `AKSI_MATIKAN` to the running service and restores
  volume before calling stop. Keep the explicit stop action in the notification and in
  `PlaybackState` for Android 13 and newer. Session pause and stop actions end the alarm through the
  same cleanup path.

## Device verification

After scheduler, receiver, service or ring-screen changes, exercise the chain on a device or
identify the checks still requiring device verification. Include delivery on a locked screen, DND
bypass, boot and permission-grant re-arming, muting a prayer whose alarm is pending, and muting all
five.

After native or `Servis10Menit` changes, check audible speaker output through the alarm stream,
including with media volume muted. Check stream availability and underruns after Doze, non-subuh
looping until stopped and the subuh handoff to tarhim followed by re-arming. Check volume
restoration through all three stop paths. Native compilation and waveform measurements alone leave
these behaviors unverified.