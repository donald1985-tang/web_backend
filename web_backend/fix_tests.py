import os

test_dir = "/Users/tang/workspace/web_backend/web-workflow/src/test/java/com/example/web_backend/workflow"

replacements = {
    "com.example.web_backend.workflow.dto.WorkflowActionRequest": "com.example.web_backend.workflow.req.WorkflowActionReq",
    "com.example.web_backend.workflow.dto.WorkflowTaskDTO": "com.example.web_backend.workflow.vo.WorkflowTaskVO",
    "com.example.web_backend.workflow.dto.WorkflowRecordDTO": "com.example.web_backend.workflow.vo.WorkflowRecordVO",
    "WorkflowActionRequest": "WorkflowActionReq",
    "WorkflowTaskDTO": "WorkflowTaskVO",
    "WorkflowRecordDTO": "WorkflowRecordVO"
}

for filename in os.listdir(test_dir):
    if filename.endswith(".java"):
        filepath = os.path.join(test_dir, filename)
        with open(filepath, 'r') as f:
            content = f.read()
        
        new_content = content
        for old, new in replacements.items():
            new_content = new_content.replace(old, new)
        
        if new_content != content:
            with open(filepath, 'w') as f:
                f.write(new_content)
            print(f"Updated {filename}")
