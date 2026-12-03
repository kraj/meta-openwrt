# This file Copyright (C) 2015 Khem Raj <raj.kem@gmail.com> and
#
# It is released under the MIT license.  See COPYING.MIT
# for the terms.

FILES_SOLIBSDEV = ""

inherit openwrt-lua
inherit openwrt-virtual-runtimes

# OpenWrt scripts expect some tools in /sbin. Create ${base_sbindir}/<name> -> <target>;
# with usrmerge ${base_sbindir} is ${sbindir}, where the tool already lives.
# Usage: openwrt_base_sbin_link <target> [<name>]
openwrt_base_sbin_link() {
    if [ "${base_sbindir}" != "${sbindir}" ]; then
        install -d ${D}${base_sbindir}
        ln -sf $1 ${D}${base_sbindir}/${2:-$(basename $1)}
    fi
}
