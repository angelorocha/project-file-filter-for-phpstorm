#!/usr/bin/env python3
"""Validate the effective plugin descriptor inside the installable distribution."""
import io
import sys
import xml.etree.ElementTree as ET
import zipfile


def validate(path: str, version: str) -> None:
    descriptors = []
    with zipfile.ZipFile(path) as distribution:
        if distribution.testzip() is not None:
            raise ValueError("Corrupt plugin distribution")
        for entry in distribution.namelist():
            if not entry.endswith('.jar'):
                continue
            with zipfile.ZipFile(io.BytesIO(distribution.read(entry))) as jar:
                if 'META-INF/plugin.xml' in jar.namelist():
                    root = ET.fromstring(jar.read('META-INF/plugin.xml'))
                    if root.findtext('id') == 'app.projectfilefilter':
                        descriptors.append(root)
    if len(descriptors) != 1:
        raise ValueError("Expected exactly one Project File Filter descriptor")
    root = descriptors[0]
    idea = root.find('idea-version')
    if root.findtext('version') != version:
        raise ValueError("Packaged plugin version does not match release version")
    if idea is None or idea.get('since-build') != '242' or 'until-build' in idea.attrib:
        raise ValueError("Packaged plugin must target build 242 onward without an upper bound")
    print(f"Verified distribution {version}: since-build=242, no until-build")


if __name__ == '__main__':
    if len(sys.argv) != 3:
        raise SystemExit('Usage: validate_distribution.py PLUGIN_ZIP VERSION')
    validate(sys.argv[1], sys.argv[2])
