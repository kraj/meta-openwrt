# Copyright (C) 2015 Khem Raj <raj.khem@gmail.com>
# Copyright (C) 2018 Daniel Dickinson <cshored@thecshore.com>
# Released under the MIT license (see COPYING.MIT for the terms)

DESCRIPTION = "OpenWrt Network interface configuration daemon"
HOMEPAGE = "http://git.openwrt.org/?p=project/netifd.git;a=summary"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://main.c;beginline=1;endline=13;md5=572cd47ba0e377b26331e67e9f3bc4b3"
SECTION = "base"
DEPENDS = "json-c libubox ubus libnl-tiny uci ucode udebug"

SRC_URI = "\
          git://git.openwrt.org/project/netifd.git;protocol=https;branch=master;name=netifd \
          file://0001-build-generate-ethtool-modes.h-in-an-out-of-tree-bui.patch \
          file://0001-netifd-fix-const-discard-warnings-in-attr-devtype-pa.patch \
          file://0002-device-remove-unused-__devlock-counter.patch \
          file://100-Fix-IFF_LOWER_UP-define.patch \
          file://network.config \
	      file://0001-resolv.conf.auto-Use-run-instead-of-tmp.patch \
          "

SRCREV_netifd = "cbb83a1857407a28a63dc09412a1f209195914ef"


inherit cmake pkgconfig openwrt openwrt-services update-alternatives openwrt-base-files

SRCREV_openwrt = "${OPENWRT_SRCREV}"

OECMAKE_C_FLAGS += "-I${STAGING_INCDIR}/libnl-tiny -Wno-error=cpp -Wimplicit-fallthrough"
EXTRA_OECMAKE += "-DLIBNL_LIBS=-lnl-tiny"
# The ethtool ioctl buffers embed flexible-array structs, a GNU extension
CFLAGS:append:toolchain-clang = " -Wno-gnu-variable-sized-type-not-at-end"

do_configure:prepend () {
    # replace hardcoded '/lib/' with '${base_libdir}/'
    grep -rnl "/lib/" ${OPENWRT_BASEPATH}/package/network/config/netifd/ | xargs sed -i "s:/lib/:${base_libdir}/:g"
}

do_install:append() {
    F=${OPENWRT_BASEPATH}/package/network/config/netifd/files
    install -d ${D}${base_sbindir} ${D}${base_libdir}/netifd ${D}${sysconfdir} ${D}${prefix}
    # cp because recursive
    cp -dR --preserve=mode,links $F/sbin/* ${D}${base_sbindir}/
    cp -dR --preserve=mode,links $F/lib/* ${D}${base_libdir}/
    cp -dR --preserve=mode,links $F/etc/* ${D}${sysconfdir}/
    cp -dR --preserve=mode,links $F/usr/* ${D}${prefix}/
    cp -dR --preserve=mode,links ${S}/scripts/* ${D}${base_libdir}/netifd/

    install -Dm 0644 ${OPENWRT_BASEPATH}/package/base-files/files/lib/functions/network.sh ${D}${base_libdir}/functions/network.sh
    install -Dm 0755 ${OPENWRT_BASEPATH}/package/base-files/files/etc/uci-defaults/12_network-generate-ula ${D}${sysconfdir}/uci-defaults/12_network-generate-ula
    install -Dm 0755 ${OPENWRT_BASEPATH}/package/base-files/files/etc/uci-defaults/14_network-generate-duid ${D}${sysconfdir}/uci-defaults/14_network-generate-duid

    ${@bb.utils.contains('COMBINED_FEATURES', 'wifi', 'install -Dm 0755 ${OPENWRT_BASEPATH}/package/network/config/wifi-scripts/files/sbin/wifi ${D}${base_sbindir}/wifi', '', d)}

    install -dm 0755 ${D}${sysconfdir}/config

    # If config_generate is not present we need a default network config
    ${@bb.utils.contains('IMAGE_INSTALL', 'base-files ', '', 'install -Dm 0644 ${UNPACKDIR}/network.config ${D}${sysconfdir}/config/network', d)}
    # FIXME: Handle wireless case without config_generate

    openwrt_base_sbin_link /usr/sbin/netifd

    # Be prepared for both procd and systemd/sysvinit style module loading
    install -dm 0755 ${D}${sysconfdir}/modules.d ${D}${sysconfdir}/modules-load.d
    echo "bridge" >${D}${sysconfdir}/modules.d/30-bridge
    echo "bridge" >${D}${sysconfdir}/modules-load.d/bridge.conf
}

ALTERNATIVE:${PN} = "ifup ifdown default.script"

ALTERNATIVE_PRIORITY = "40"
ALTERNATIVE_PRIORITY_pkg[default.script] = "60"
ALTERNATIVE_LINK_NAME[ifup] = "${base_sbindir}/ifup"
ALTERNATIVE_LINK_NAME[ifdown] = "${base_sbindir}/ifdown"
ALTERNATIVE_LINK_NAME[default.script] = "/usr/share/udhcpc/default.script"

FILES:${PN} += "\
               /usr/share/udhcpc/default.script* \
               ${base_libdir}/netifd \
               ${base_libdir}/network \
               ${base_libdir}/functions/network.sh \
               ${@bb.utils.contains('IMAGE_INSTALL', 'base-files ', '', '${sysconfdir}/config/network', d)} \
               ${@bb.utils.contains('COMBINED_FEATURES', 'wifi', '${base_sbindir}/wifi', '', d)} \
               "

CONFFILES:${PN}:append = "\
                         ${sysconfdir}/config/network \
                         ${sysconfdir}/config/wireless \
	                 "

RDEPENDS:${PN} += "\
                  bridge-utils \
                  base-files-scripts-openwrt \
                  ucode \
                  "
