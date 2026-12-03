# Copyright (C) 2015 Khem Raj <raj.khem@gmail.com>
# Released under the MIT license (see COPYING.MIT for the terms)

SUMMARY = "Library and utility for the Unified Configuration Interface for OpenWrt"
HOMEPAGE = "http://wiki.openwrt.org/doc/uci"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://uci.h;beginline=1;endline=13;md5=0ee862ed12171ee619c8c2eb7eff77f2"
SECTION = "base"
DEPENDS = "libubox lua5.1"

SRCREV = "66127cd76c5d0bd46d5a90302cc6110f53a4e2f8"
SRC_URI = "git://git.openwrt.org/project/uci.git;protocol=https;branch=master;name=uci \
           "

OR = "${OPENWRT_BASEPATH}/package/system/uci/files"

inherit cmake pkgconfig openwrt openwrt-base-files

SRCREV_openwrt = "${OPENWRT_SRCREV}"

OECMAKE_C_FLAGS += "-I${STAGING_INCDIR}/lua5.1"

do_install:append() {
    install -Dm 0755 ${OR}/lib/config/uci.sh ${D}${nonarch_base_libdir}/config/uci.sh

    install -dm 0755 ${D}${sbindir}
    ln -s /usr/bin/uci ${D}${sbindir}/uci
    openwrt_base_sbin_link /usr/bin/uci
}

FILES:${PN} += "${nonarch_base_libdir}/config"
