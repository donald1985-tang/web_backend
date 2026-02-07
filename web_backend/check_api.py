import urllib.request
import json

try:
    with urllib.request.urlopen("http://localhost:8080/v3/api-docs") as url:
        data = json.loads(url.read().decode())
        print("Paths found:")
        for path in data['paths']:
            if path.startswith("/api/system"):
                print(path)
except Exception as e:
    print(e)
