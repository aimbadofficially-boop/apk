#!/usr/bin/env python3
"""Static checks only: not Android resource compilation or runtime tests."""
from pathlib import Path
import re
import subprocess
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1]
base = '9423d6054115767b56de7ed0b83ed18fc1eba3c2'
src = root / 'app_pojavlauncher/src/main'
xml_paths = [
    'layout/activity_pojav_launcher.xml', 'layout/fragment_launcher.xml',
    'layout/fragment_select_auth_method.xml', 'xml/pref_video.xml', 'values/strings_a50.xml',
    'values/colors.xml', 'values/styles.xml', 'drawable/ember_mark.xml',
    'mipmap-anydpi/ember_launcher.xml', 'mipmap-anydpi-v26/ember_launcher.xml',
]
strings = {el.attrib['name'] for el in ET.parse(src / 'res/values/strings_a50.xml').getroot()}
a = '{http://schemas.android.com/apk/res/android}'
for path in xml_paths:
    tree = ET.parse(src / 'res' / path)
    ids = [el.attrib[a+'id'] for el in tree.iter() if a+'id' in el.attrib]
    assert len(ids) == len(set(ids)), 'duplicate view IDs in ' + path
    for value in re.findall(r'@string/((?:a50_|ember_)\w+)', (src / 'res' / path).read_text()):
        assert value in strings, 'missing A50 string ' + value
ET.parse(src / 'AndroidManifest.xml')
print('PASS: eleven changed/new XML files parse; new string references and per-file IDs checked')

menu = (src / 'java/net/kdt/pojavlaunch/fragments/MainMenuFragment.java').read_text()
layout = (src / 'res/layout/fragment_launcher.xml').read_text()
for shortcut in ('content', 'accounts', 'settings'):
    key = 'a50_' + shortcut + '_shortcut'
    assert 'R.id.' + key in menu and '@+id/' + key in layout
assert 'if (!hasOnlineProfile())' in menu
assert 'if (accounts.getCount() <= 1) ExtraCore.setValue(ExtraConstants.SELECT_AUTH_METHOD, true);' in menu
assert 'else accounts.performClick();' in menu
assert 'ModpackCreateFragment.TAG' in menu
print('PASS: shortcut source/layout wiring and explicit content/no-account guard patterns present')

# Avoid silently altering entitlement, local-account, token, or renderer safeguards.
protected = [
    'java/net/kdt/pojavlaunch/fragments/LocalLoginFragment.java',
    'java/net/kdt/pojavlaunch/authenticator/microsoft/MicrosoftBackgroundLogin.java',
    'java/net/kdt/pojavlaunch/fragments/MicrosoftLoginFragment.java',
    'java/net/kdt/pojavlaunch/Tools.java',
    'java/net/kdt/pojavlaunch/prefs/LauncherPreferences.java',
    'java/com/kdt/mcgui/mcAccountSpinner.java',
]
for path in protected:
    repo_path = 'app_pojavlauncher/src/main/' + path
    original = subprocess.check_output(['git', 'show', base + ':' + repo_path], cwd=root)
    assert original == (src / path).read_bytes(), 'protected upstream file changed: ' + path
print('PASS: six protected auth/account/settings utility sources match exact upstream baseline')
build_original = subprocess.check_output(['git', 'show', base + ':app_pojavlauncher/build.gradle'], cwd=root).decode()
build_modified = (root / 'app_pojavlauncher/build.gradle').read_text()
assert build_modified.replace('            resValue "string", "ember_app_name", "Ember Launcher (Dev)"\n', '').replace('            resValue "string", "ember_app_name", "Ember Launcher"\n', '') == build_original
manifest_original = subprocess.check_output(['git', 'show', base + ':app_pojavlauncher/src/main/AndroidManifest.xml'], cwd=root).decode()
manifest_modified = (src / 'AndroidManifest.xml').read_text()
expected = manifest_original.replace('@mipmap/ic_launcher_round', '@mipmap/ember_launcher').replace('@mipmap/ic_launcher', '@mipmap/ember_launcher').replace('@string/app_name', '@string/ember_app_name').replace('@string/app_short_name', '@string/ember_app_name')
assert expected == manifest_modified
print('PASS: build/manifest changes are branding-only; application ID, namespace, providers and permissions unchanged')

def luminance(hex_color):
    values = [int(hex_color[i:i+2], 16)/255 for i in (1, 3, 5)]
    values = [v/12.92 if v <= .04045 else ((v+.055)/1.055)**2.4 for v in values]
    return sum(x*y for x, y in zip(values, (.2126, .7152, .0722)))
contrast = 1.05/(luminance('#9B5700')+.05)
assert contrast >= 4.5
print(f'PASS: white text on Ember button color has {contrast:.2f}:1 contrast (computed, not device-verified)')
print('NOT RUN: Android compilation, UI rendering, login, downloads/install, renderer or device performance')
