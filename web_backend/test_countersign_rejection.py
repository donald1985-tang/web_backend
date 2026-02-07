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
    print("Starting Countersign Workflow Rejection Test...")
    
    # 1. Start Process
    print_step("1. Start Process 'countersignProcess'")
    start_payload = {
        "processDefinitionKey": "countersignProcess",
        "assignee": USER_INITIATOR,
        "businessKey": f"CN-TEST-{int(time.time())}",
        "variables": {
            "assignee": USER_INITIATOR,
            "assigneeList": [USER_APPROVER1, USER_APPROVER2]
        }
    }
    res = request("POST", "/start", start_payload)
    if res.get('code') == 200:
        process_instance_id = res['data']
        print(f"Process Started. Instance ID: {process_instance_id}")
    else:
        print(f"Failed to start process. Response: {res}")
        sys.exit(1)

    # 2. Get Todo (Should be Submit Apply)
    print_step("2. Check for Submit Task")
    res = request("GET", "/todo", params={"userId": USER_INITIATOR})
    tasks = res['data']
    submit_task = next((t for t in tasks if t['processInstanceId'] == process_instance_id and t['taskName'] == '提交申请'), None)
    
    if submit_task:
        print(f"Found Submit Task: {submit_task['taskId']}")
    else:
        print(f"Submit Task not found for user {USER_INITIATOR}!")
        print(f"Current tasks: {[t['taskName'] for t in tasks]}")
        sys.exit(1)

    # 3. Complete Submit Task
    print_step("3. Complete Submit Task")
    complete_payload = {
        "taskId": submit_task['taskId'],
        "variables": {
            "assigneeList": [USER_APPROVER1, USER_APPROVER2]
        }
    }
    request("POST", "/complete", complete_payload)
    print("Submit Task Completed")

    # 4. Check for Countersign Tasks
    print_step("4. Check for Countersign Tasks")
    time.sleep(1) # Wait for flowable to transition
    res1 = request("GET", "/todo", params={"userId": USER_APPROVER1})
    res2 = request("GET", "/todo", params={"userId": USER_APPROVER2})
    
    task1 = next((t for t in res1['data'] if t['processInstanceId'] == process_instance_id), None)
    task2 = next((t for t in res2['data'] if t['processInstanceId'] == process_instance_id), None)
    
    if task1 and task2:
        print(f"Found Countersign Task for Approver 1 (admin): {task1['taskId']}")
        print(f"Found Countersign Task for Approver 2 (manager): {task2['taskId']}")
    else:
        print("Countersign tasks not found!")
        if task1: print("Found task for user 1")
        if task2: print("Found task for user 2")
        sys.exit(1)

    # 5. Reject Task by Approver 1
    print_step("5. Reject Countersign Task by Approver 1 -> Submit Task")
    reject_payload = {
        "taskId": task1['taskId'],
        "processInstanceId": process_instance_id,
        "targetActivityId": "submitTask",
        "comment": "会签驳回测试",
        "rejectType": 1  # Cancel all parallel instances
    }
    request("POST", "/reject", reject_payload)
    print("Rejection request sent")

    # 6. Verify back at Submit Task
    print_step("6. Verify Rejection Result")
    res = request("GET", "/todo", params={"userId": USER_INITIATOR})
    current_tasks = [t for t in res['data'] if t['processInstanceId'] == process_instance_id]
    
    submit_task_new = next((t for t in current_tasks if t['taskName'] == '提交申请'), None)
    
    if submit_task_new:
        print(f"Success! Back at: {submit_task_new['taskName']} (ID: {submit_task_new['taskId']})")
    else:
        print(f"Failed. Current tasks: {[t['taskName'] for t in current_tasks]}")
        sys.exit(1)

    # 7. Show History
    print_step("7. Flow Records (getProcessHistory)")
    res = request("GET", f"/history/{process_instance_id}")
    records = res['data']
    for r in records:
        comment = r.get('comment') if r.get('comment') else ""
        print(f"[{r['activityName']}] Assignee: {r['userRealName']} | Status: {r['status']} | Comment: {comment}")

    # 8. Show Approval Records
    print_step("8. Audit Records (getApprovalRecords)")
    res = request("GET", f"/approvals/{process_instance_id}")
    records = res['data']
    for r in records:
        comment = r.get('comment') if r.get('comment') else ""
        print(f"[{r['activityName']}] Assignee: {r['userRealName']} | Status: {r['status']} | Comment: {comment}")

if __name__ == "__main__":
    main()
