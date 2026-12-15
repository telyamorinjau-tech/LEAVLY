"""Send a non-sensitive test message using your own authorized Google Cloud credentials.
Requires: pip install google-auth requests; gcloud auth application-default login.
Never place credentials or tokens in source, shell history or tickets.
"""
import argparse, getpass, google.auth, requests
from google.auth.transport.requests import Request
p=argparse.ArgumentParser(); p.add_argument("--project",required=True); p.add_argument("--employee",choices=["ava","leo","maya"],required=True); a=p.parse_args()
token=getpass.getpass("FCM test registration token: ").strip()
if not token: raise SystemExit("Missing token")
creds,_=google.auth.default(scopes=["https://www.googleapis.com/auth/firebase.messaging"]); creds.refresh(Request())
body={"message":{"token":token,"data":{"employee":a.employee,"category":"Transactions","title":"LEAVLY test update","body":"Demo push delivery test"}}}
r=requests.post(f"https://fcm.googleapis.com/v1/projects/{a.project}/messages:send",headers={"Authorization":f"Bearer {creds.token}"},json=body,timeout=30)
if not r.ok: raise SystemExit(f"FCM rejected request: HTTP {r.status_code}")
print("FCM accepted the test message; verify receipt on the phone.")
