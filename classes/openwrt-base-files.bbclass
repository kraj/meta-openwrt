# This file Copyright (C) 2015 Khem Raj <raj.khem@gmail.com> and
# Copyright (C) 2018 Daniel Dickinson <cshored@thecshore.com>
#
# It is released under the MIT license.  See COPYING.MIT
# for the terms.

# Use this git SRCREV for all recipes that pull files out of openwrt repository
# Head of the openwrt-25.12 release branch

OPENWRT_SRCREV = "1ae48a30b49e7bce0b4df7b0b3982ab5b2adbe11"

LICENSE:append = " AND GPL-2.0-or-later"

OPENWRT_BASEPATH ?= "${UNPACKDIR}/openwrt"

LIC_FILES_CHKSUM:append = " file://${OPENWRT_BASEPATH}/COPYING;md5=a8db84c7a073d2878849eee8eb0f5daa"

SRC_URI:append = "\
	git://github.com/openwrt/openwrt.git;branch=openwrt-25.12;protocol=https;name=openwrt;destsuffix=openwrt \
	"

SRCREV_FORMAT:prepend = "openwrt_"
