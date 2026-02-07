import urllib.request
import urllib.parse
import json
import time
import sys

BASE_URL = "http://localhost:8080/api/workflow"
USER_INITIATOR = "3"
USER_APPROVER1 = "1"
USER_APPROVER2 = "2"
HEADERS = {'Content-Type': 'application/json'}

def request(method, endpoint, data=None, params=None):
    url = f"{BASE_URL}{endpoint}"
    if params:
        query_string = urllib.parse.urlencode(params)
        url = f"{url}?{query_string}"
    
    req_data = None
    if data:
        req_data = json.dumps(data).encode('utf-8')
    
    req = urllib.request.Request(url, data=req_data, headers=HEADERS, method=method)
    
    try:
        with urllib.request.urlopen(req) as response:
            res_body = response.read().decode('utf-8')
            return json.loads(res_body)
    except urllib.error.HTTPError as e:
        print(f"HTTP Error {e.code}: {e.reason}")
        print(e.read().decode('utf-8'))
        sys.exit(1)
    except Exception as e:
        print(f"Error: {e}")
        sys.exit(1)

def print_step(step):
    print(f"\n{'='*20} {step} {'='*20}")

def main():
    print("Starting Full Countersign Cycle Test...")
    
    # 1. Start Process
    print_step("1. Start")
    start_payload = {
        "processDefinitionKey": "countersignProcess",
        "assignee": USER_INITIATOR,
        "variables": {
            "assignee": USER_INITIATOR,
            "assigneeList": [USER_APPROVER1, USER_APPROVER2]
        }
    }
    res = request("POST", "/start", start_payload)
    instance_id = res['data']
    print(f"Process Started: {instance_id}")

    # 2. First Submit
    print_step("2. First Submit")
    res = request("GET", "/todo", params={"userId": USER_INITIATOR})
    task = next(t for t in res['data'] if t['processInstanceId'] == instance_id)
    request("POST", "/complete", {"taskId": task['taskId'], "variables": {"assigneeList": [USER_APPROVER1, USER_APPROVER2]}})
    print("Submitted to Countersign")

    # 3. Approver 1 Rejects
    print_step("3. Approver 1 (Admin) Rejects")
    time.sleep(1)
    res = request("GET", "/todo", params={"userId": USER_APPROVER1})
    task = next(t for t in res['data'] if t['processInstanceId'] == instance_id)
    request("POST", "/reject", {
        "taskId": task['taskId'],
        "processInstanceId": instance_id,
        "targetActivityId": "submitTask",
        "comment": "驳回修改资料",
        "rejectType": 1
    })
    print("Rejected back to Submit")

    # 4. Resubmit
    print_step("4. Resubmit")
    time.sleep(1)
    res = request("GET", "/todo", params={"userId": USER_INITIATOR})
    task = next(t for t in res['data'] if t['processInstanceId'] == instance_id)
    request("POST", "/complete", {"taskId": task['taskId'], "variables": {"assigneeList": [USER_APPROVER1, USER_APPROVER2]}})
    print("Resubmitted to Countersign")

    # 5. Approver 1 Approves
    print_step("5. Approver 1 (Admin) Approves")
    time.sleep(1)
    res = request("GET", "/todo", params={"userId": USER_APPROVER1})
    task = next(t for t in res['data'] if t['processInstanceId'] == instance_id)
    request("POST", "/complete", {"taskId": task['taskId'], "comment": "同意，资料已补全"})
    print("Admin Approved")

    # 6. Approver 2 Approves
    print_step("6. Approver 2 (Manager) Approves")
    time.sleep(1)
    res = request("GET", "/todo", params={"userId": USER_APPROVER2})
    task = next(t for t in res['data'] if t['processInstanceId'] == instance_id)
    request("POST", "/complete", {"taskId": task['taskId'], "comment": "同意"})
    print("Manager Approved. Process should end.")

    # 7. Final Results
    print_step("7. Final Flow History")
    res = request("GET", f"/history/{instance_id}")
    print(json.dumps(res['data'], indent=2, ensure_ascii=False))

    print_step("8. Final Audit Records")
    res = request("GET", f"/approvals/{instance_id}")
    print(json.dumps(res['data'], indent=2, ensure_ascii=False))

if __name__ == "__main__":
    main()
