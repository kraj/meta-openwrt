# Copyright (C) 2015 Khem Raj <raj.khem@gmail.com>
# Released under the MIT license (see COPYING.MIT for the terms)

DESCRIPTION = "OpenWrt uqmi utility"
HOMEPAGE = "http://git.openwrt.org/?p=project/uqmi.git;a=summary"
LICENSE = "LGPL-2.0-or-later"
LIC_FILES_CHKSUM = "file://uqmi/uqmi.c;beginline=1;endline=20;md5=3f7041e5710007661d762bb6043a69c6"
SECTION = "base"
DEPENDS = "libubox json-c"

SRC_URI = "git://git.openwrt.org/project/uqmi.git;protocol=https;branch=master \
           file://0001-CMakeLists.txt-Pass-Wno-dangling-pointer-only-when-s.patch \
           "
SRCREV = "7914da43cddaaf6cfba116260c81e6e9adffd5ab"


inherit cmake pkgconfig openwrt

B = "${S}"

FILES:${PN}  += "${libdir}/*"
