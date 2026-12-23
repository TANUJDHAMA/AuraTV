#!/system/bin/sh
# Clear HiTvService's stock IVolumeController via native Binder call (TX 56 = setVolumeController(null)).
# Runs once at boot: ~1ms, zero Java VM, zero RAM overhead.
export PATH=/sbin:/system/sbin:/system/bin:/system/xbin:/vendor/bin

i=0
while [ $i -lt 45 ]; do
    if /system/bin/dumpsys audio 2>/dev/null | /system/bin/grep -q "mVolumeController=VolumeController(android\.os\.BinderProxy"; then
        /system/bin/service call audio 56 null >/dev/null 2>&1
        if /system/bin/dumpsys audio 2>/dev/null | /system/bin/grep -q "mVolumeController=VolumeController(null"; then
            exit 0
        fi
    fi
    sleep 1
    i=$((i + 1))
done
exit 0
