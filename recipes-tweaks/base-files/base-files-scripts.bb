# Copyright (C) 2018 Daniel Dickinson <cshored@thecshore.com>
# Released under the MIT license.  See COPYING.MIT for terms

inherit openwrt openwrt-base-files

DESCRIPTION = "Subpackages from base-files from OpenWrt core"
HOMEPAGE = "http://wiki.openwrt.org/"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=a8db84c7a073d2878849eee8eb0f5daa"

FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}-scripts:"

SRC_URI += "git://github.com/openwrt/openwrt.git;protocol=https;branch=openwrt-25.12 \
           "

SRCREV = "${OPENWRT_SRCREV}"

SC = "${S}/package/base-files/files"

do_configure[noexec] = "1"
do_compile[noexec] = "1"

PACKAGES = "\
           ${PN}-openwrt \
           ${PN}-sysupgrade \
           "

do_install:append () {
    mkdir -p ${D}${sysconfdir}/config

    install -Dm 0644 ${SC}/lib/functions.sh ${D}${nonarch_base_libdir}/functions.sh
    install -Dm 0644 ${SC}/lib/functions/uci-defaults.sh ${D}${nonarch_base_libdir}/functions/uci-defaults.sh
    install -Dm 0644 ${SC}/lib/functions/system.sh ${D}${nonarch_base_libdir}/functions/system.sh
    install -Dm 0755 ${SC}/bin/ipcalc.sh ${D}${base_bindir}/ipcalc.sh
    install -Dm 0644 ${SC}/etc/sysupgrade.conf ${D}${sysconfdir}/sysupgrade.conf
    install -Dm 0755 ${SC}/sbin/sysupgrade ${D}${base_sbindir}/sysupgrade
    install -Dm 0755 ${SC}/sbin/firstboot ${D}${base_sbindir}/firstboot

    install -dm 0755 ${D}${nonarch_base_libdir}
    cp -dR --preserve=mode,links ${SC}/lib/upgrade ${D}${nonarch_base_libdir}
}

FILES:${PN}-openwrt = "\
                      ${nonarch_base_libdir}/functions.sh \
                      ${nonarch_base_libdir}/functions/uci-defaults.sh \
                      ${nonarch_base_libdir}/functions/system.sh \
                      ${base_bindir}/ipcalc.sh \
                      ${sysconfdir}/config \
                      "

FILES:${PN}-sysupgrade = "\
                         ${sysconfdir}/sysupgrade.conf \
                         ${base_sbindir}/sysupgrade \
                         ${nonarch_base_libdir}/upgrade/* \
                         ${base_sbindir}/firstboot \
                         "

CONFFILES:${PN}-openwrt += "\
                           ${sysconfdir}/config \
                           "

CONFFILES:${PN}-sysupgrade += "\
                              ${sysconfdir}/sysupgrade.conf \
                              "

PACKAGE_ARCH = "${MACHINE_ARCH}"
