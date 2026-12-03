# Copyright (C) 2016 Khem Raj <raj.khem@gmail.com>
# Released under the MIT license (see COPYING.MIT for the terms)

DESCRIPTION = "OpenWrt filesystem utilities"
HOMEPAGE = "https://git.openwrt.org/?p=project/fstools.git;a=summary"
# libubi is under GPL
# libblkid-tiny is PD
# libfstools is LGPL
LICENSE = "LGPL-2.1-only AND GPL-2.0-only AND LicenseRef-PD"
LIC_FILES_CHKSUM = "file://ubi.c;beginline=1;endline=17;md5=8ccc371d64f0b3a8d91065b678dc7095"
SECTION = "base"
DEPENDS += "util-linux ubus"

SRC_URI = "git://git.openwrt.org/project/fstools.git;protocol=https;branch=master \
           file://0001-Define-GLOB_ONLYDIR-if-not-available.patch \
           file://0001-libubi-Use-void-to-mark-unused-descriptors.patch \
          "

SRCREV = "16718b6e3c0fc7db7be6ae5848db0eae88ac8a8b"


inherit cmake pkgconfig openwrt

EXTRA_OECMAKE += "${EXTRA_OECONF}"

# avoids build breaks when using no-static-libs.inc
DISABLE_STATIC = ""

PACKAGECONFIG ??= "extroot"

PACKAGECONFIG[extroot] = "-DCMAKE_UBIFS_EXTROOT=ON,,libubox uci,"

do_install:append() {
	openwrt_base_sbin_link /usr/sbin/mount_root
	openwrt_base_sbin_link /usr/sbin/jffs2reset
}

FILES:${PN}  += "${libdir}/*"
