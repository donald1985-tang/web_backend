import urllib.request
import urllib.parse
import json
import time
import sys

BASE_URL = "http://localhost:8080/api/workflow"
USER_ID = "user1"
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
    print("Starting Parallel Workflow Integration Test...")
    
    # 1. Start Process
    print_step("1. Start Process 'parallel-process'")
    start_payload = {
        "processDefinitionKey": "parallel-process",
        "assignee": USER_ID,
        "businessKey": f"TEST-{int(time.time())}",
        "variables": {"assignee": USER_ID}
    }
    res = request("POST", "/start", start_payload)
    if res.get('code') == 200:
        process_instance_id = res['data']
        print(f"Process Started. Instance ID: {process_instance_id}")
    else:
        print(f"Failed to start process. Response: {res}")
        sys.exit(1)

    # 2. Get Todo (Should be Task A)
    print_step("2. Check for Task A")
    res = request("GET", "/todo", params={"userId": USER_ID})
    tasks = res['data']
    task_a = next((t for t in tasks if t['processInstanceId'] == process_instance_id and t['taskName'] == 'Task A'), None)
    
    if task_a:
        print(f"Found Task A: {task_a['taskId']}")
    else:
        print("Task A not found!")
        sys.exit(1)

    # 3. Complete Task A
    print_step("3. Complete Task A")
    complete_payload = {
        "taskId": task_a['taskId'],
        "variables": {}
    }
    request("POST", "/complete", complete_payload)
    print("Task A Completed")

    # 4. Check for Parallel Tasks (Task B1 & Task B2)
    print_step("4. Check for Parallel Tasks (B1 & B2)")
    res = request("GET", "/todo", params={"userId": USER_ID})
    tasks = res['data']
    current_tasks = [t for t in tasks if t['processInstanceId'] == process_instance_id]
    
    task_b1 = next((t for t in current_tasks if t['taskName'] == 'Task B1'), None)
    task_b2 = next((t for t in current_tasks if t['taskName'] == 'Task B2'), None)
    
    if task_b1 and task_b2:
        print(f"Found Task B1: {task_b1['taskId']}")
        print(f"Found Task B2: {task_b2['taskId']}")
    else:
        print(f"Expected Task B1 and B2. Found: {[t['taskName'] for t in current_tasks]}")
        sys.exit(1)

    # 5. Reject Task B1 (Parallel Reject)
    print_step("5. Reject Task B1 -> Task A (Parallel Reject)")
    reject_payload = {
        "taskId": task_b1['taskId'],
        "processInstanceId": process_instance_id,
        "targetActivityId": "taskA",  # The ID from BPMN XML
        "comment": "Testing parallel reject",
        "rejectType": 1
    }
    request("POST", "/reject", reject_payload)
    print("Rejection request sent")

    # 6. Verify back at Task A and B2 is gone
    print_step("6. Verify Rejection Result")
    res = request("GET", "/todo", params={"userId": USER_ID})
    tasks = res['data']
    current_tasks = [t for t in tasks if t['processInstanceId'] == process_instance_id]
    
    task_a_new = next((t for t in current_tasks if t['taskName'] == 'Task A'), None)
    
    if len(current_tasks) == 1 and task_a_new:
        print(f"Success! Back at: {task_a_new['taskName']} (ID: {task_a_new['taskId']})")
        print("Parallel tasks B1 and B2 successfully cleaned up.")
    else:
        print(f"Failed. Current tasks: {[t['taskName'] for t in current_tasks]}")
        sys.exit(1)

    print("\nTEST PASSED SUCCESSFULLY!")

if __name__ == "__main__":
    main()
