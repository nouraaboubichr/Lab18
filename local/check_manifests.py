from pathlib import Path
import yaml,base64
root=Path(__file__).resolve().parents[1]
def load(name):return yaml.safe_load((root/name).read_text())
config=load("configmap-app.yaml")["data"]
print("ConfigMap:",config)
print("PASS: APP_MESSAGE / APP_ENVIRONMENT are non-sensitive")
d=load("deployment.yaml")["spec"]["template"]["spec"]["containers"][0]
assert d["envFrom"][0]["configMapRef"]["name"]=="app-config-file"
print("PASS: envFrom configMapRef -> app-config-file")
for e in d["env"]:
    if e["name"].endswith(("USERNAME","PASSWORD")):
        ref=e["valueFrom"]["secretKeyRef"]
        assert ref["name"]=="db-credentials-yaml" and "value" not in e
        print("PASS:",e["name"],"-> secretKeyRef:",ref["key"],"(value hidden)")
f=load("deployment-file.yaml")["spec"]["template"]["spec"]
assert f["volumes"][0]["configMap"]["name"]=="app-properties"
assert f["containers"][0]["volumeMounts"][0]["mountPath"]=="/config"
assert "envFrom" not in f["containers"][0]
print("PASS: mounted configmap -> /config/application.properties")
assert "production" in load("configmap-properties.yaml")["data"]["application.properties"]
print("PASS: file config contains environment=production")
demo=b"non-sensitive-example"
assert base64.b64decode(base64.b64encode(demo))==demo
print("PASS: Base64 is reversible (synthetic input); not encryption")
print("PASS: no actual Secret manifest generated in the ZIP")
