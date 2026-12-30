"""Downloads the libraries JEI and Jade require: viewer_libraries.py <minecraft version> <mods folder>."""
import json
import re
import sys
import urllib.parse
import urllib.request

API = 'https://api.modrinth.com/v2/'


def open_url(url):
    return urllib.request.urlopen(urllib.request.Request(url, headers={'User-Agent': 'Rohzek/Simple-Industry CI'}), timeout=60)


def get(path):
    with open_url(API + path) as response:
        return json.load(response)


mc, folder = sys.argv[1], sys.argv[2]
properties = open(f'versions/{mc}/gradle.properties').read()
pending = re.findall(r'^(?:jei|jade)_version=(\S+)', properties, re.M)
done = set()
while pending:
    for needed in get('version/' + pending.pop())['dependencies']:
        if needed['dependency_type'] != 'required':
            continue
        if needed['version_id']:
            version = get('version/' + needed['version_id'])
        else:
            query = urllib.parse.urlencode({'loaders': '["neoforge"]', 'game_versions': json.dumps([mc])})
            version = get(f"project/{needed['project_id']}/version?{query}")[0]
        if version['id'] in done:
            continue
        done.add(version['id'])
        pending.append(version['id'])
        jar = next((f for f in version['files'] if f['primary']), version['files'][0])
        print('library:', jar['filename'])
        with open_url(jar['url']) as response, open(f"{folder}/{jar['filename'].replace('/', '_')}", 'wb') as out:
            out.write(response.read())
