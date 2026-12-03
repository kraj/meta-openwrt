DESCRIPTION = "OpenWrt system helper toolbox"
HOMEPAGE = "http://wiki.openwrt.org/doc/techref/ubox"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://kmodloader.c;beginline=1;endline=13;md5=61e3657604f131a859b57a40f27a9d8e"
SRCREV = "6f78fa496bf36c55864a41e353df7d13f04b1077"

DEPENDS = "ubus libubox uci udebug"

SRC_URI = "\
          git://git.openwrt.org/project/ubox.git;protocol=https;branch=master \
          file://log.init \
          "


inherit cmake openwrt-services openwrt

do_install:append () {
        ${@bb.utils.contains('VIRTUAL-RUNTIME_syslog', 'ubox', 'install -Dm 0755 ${UNPACKDIR}/log.init ${D}/etc/init.d/log', '', d)}
        ${@bb.utils.contains('VIRTUAL-RUNTIME_kmod_manager', 'ubox', 'ln -s /sbin/kmodloader ${D}/usr/sbin/rmmod', '', d)}
        ${@bb.utils.contains('VIRTUAL-RUNTIME_kmod_manager', 'ubox', 'ln -s /sbin/kmodloader ${D}/usr/sbin/insmod', '', d)}
        ${@bb.utils.contains('VIRTUAL-RUNTIME_kmod_manager', 'ubox', 'ln -s /sbin/kmodloader ${D}/usr/sbin/lsmod', '', d)}
        ${@bb.utils.contains('VIRTUAL-RUNTIME_kmod_manager', 'ubox', 'ln -s /sbin/kmodloader ${D}/usr/sbin/modinfo', '', d)}
        ${@bb.utils.contains('VIRTUAL-RUNTIME_kmod_manager', 'ubox', 'ln -s /sbin/kmodloader ${D}/usr/sbin/modprobe', '', d)}
        ${@bb.utils.contains('VIRTUAL-RUNTIME_kmod_manager', 'ubox', 'openwrt_base_sbin_link /usr/sbin/kmodloader', '', d)}
        ${@bb.utils.contains('VIRTUAL-RUNTIME_syslog', 'ubox', 'openwrt_base_sbin_link /usr/sbin/logd', '', d)}
        ${@bb.utils.contains('VIRTUAL-RUNTIME_syslog', 'ubox', 'openwrt_base_sbin_link /usr/sbin/logread', '', d)}
        ${@bb.utils.contains('VIRTUAL-RUNTIME_syslog', 'ubox', 'openwrt_base_sbin_link /usr/sbin/validate_data', '', d)}
}

RDEPENDS:${PN} += "\
                  ubus \
                  libubox \
                  "

FILES:${PN} += "\
               ${libdir} \
               ${base_sbindir} \
               "
