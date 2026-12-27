"""Generate local demo credentials without printing any values."""
from pathlib import Path
import base64, secrets, json, os
root=Path(__file__).resolve().parents[1]
file=root/"secret-db.yaml"
folder=root/".secrets"
if file.exists() or folder.exists():
    raise SystemExit("Secret files already exist; refusing to overwrite.")
folder.mkdir(mode=0o700)
values={"username":"dbuser","password":secrets.token_urlsafe(24),"root-password":secrets.token_urlsafe(24)}
for key,value in values.items():
    p=folder/key
    fd=os.open(p,os.O_WRONLY|os.O_CREAT|os.O_EXCL,0o600)
    with os.fdopen(fd,"w") as stream:stream.write(value)
data={k:base64.b64encode(v.encode()).decode() for k,v in values.items()}
manifest={"apiVersion":"v1","kind":"Secret","metadata":{"name":"db-credentials-yaml"},"type":"Opaque","data":data}
fd=os.open(file,os.O_WRONLY|os.O_CREAT|os.O_EXCL,0o600)
with os.fdopen(fd,"w") as stream:json.dump(manifest,stream,indent=2)
print("Local secret manifest + key files generated; no values displayed.")
