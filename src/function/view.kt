
query = Map();
query.put("criteria","userid==" + user.get("id"));
db = zoho.cliq.getRecords("redboothdb",query);
user_id = db.get("list").get(0).get("accountid");
headers = Map();
headers.put("Content-Type","application/json");
tabList = {{"label":"WorkSpace","id":"Workspace"},{"label":"Project","id":"Project"},{"label":"TaskList","id":"TaskList"},{"label":"Files","id":"Files"},{"label":"Activity","id":"Activity"}};
buttonLabel = target.get("label");
tab_id = target.get("tab_id");
id = target.get("id");
footer = Map();
if(tab_id == "Project" && id == "changeproject")
{
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/projects"
    type :GET
    headers:headers
    connection:"redbooth1"
    ];
    options = list();
    for each  project in response
            {
                option = Map();
                id = project.get("id");
                name = project.get("name");
                option.put("label",name);
                option.put("value",id);
                options.add(option);
            }
    inputs = list();
    inputs.add({"label":"Project","name":"project","placeholder":"Choose a project from the list","multiple":false,"mandatory":true,"type":"dynamic_select","options":options});
    inputs.add({"type":"hidden","name":"hidden","value":"change"});
    form = {"type":"form","title":"Change Default Project","name":"switchproject","hint":"Select a project to set as your default in Zoho Cliq.","button_label":"Submit","inputs":inputs,"action":{"type":"invoke.function","name":"project"}};
    return form;
}
else if(tab_id == "Activity" && id == "activity")
{
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/organizations"
    type :GET
    headers:headers
    connection:"redbooth1"
    ];
    info response;
    options = List();
    for each  org in response
            {
                option = Map();
                id = org.get("id");
                name = org.get("name");
                option.put("value",id);
                option.put("label",name);
                options.add(option);
            }
    inputs = list();
    inputs.add({"label":"Activity","name":"organization","placeholder":"Choose an activity from the list","multiple":false,"mandatory":true,"type":"dynamic_select","options":options});
    inputs.add({"type":"hidden","name":"hidden","value":"activity"});
    form = {"type":"form","title":"Change Activity","name":"activity","hint":"Switch the Activity within zoho cliq","button_label":"Submit","inputs":inputs,"action":{"type":"invoke.function","name":"task"}};
    return form;
}
else if(tab_id == "TaskList" && id == "switchtasklist")
{
    parameters = Map();
    parameters.put("user_id",user_id);
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/task_lists"
    type :GET
    parameters:parameters
    headers:headers
    connection:"redbooth1"
    ];
    options = list();
    if(response.size() == 0)
    {
        return {"text":"There are no Tasklists in this user account","status":"failure","type":"banner"};
    }
    else
    {
        for each  tasklist in response
                {
                    option = Map();
                    id = tasklist.get("id");
                    name = tasklist.get("name");
                    option.put("value",id);
                    option.put("label",name);
                    options.add(option);
                }
        inputs = list();
        inputs.add({"label":"TaskLists","name":"tasklist","type":"dynamic_select","placeholder":"Choose a tasklist from the list","multiple":false,"mandatory":true,"options":options});
        inputs.add({"type":"hidden","name":"hidden","value":"switchtasklist"});
        form = {"type":"form","title":"Change Task List","name":"form","hint":"Select a task list to switch within Zoho Cliq","button_label":"Submit","actions":{"submit":{"type":"invoke.function","name":"tasklist"}},"inputs":inputs};
        return form;
    }
}
else if(id.containsIgnoreCase("update") && tab_id == "TaskList")
{
    info "update";
    splitList = id.toList("|");
    tasklist_id = splitList.get(1);
    parameters = Map();
    parameters.put("id",tasklist_id);
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/task_lists/" + tasklist_id
    type :GET
    parameters:parameters
    headers:headers
    connection:"redbooth1"
    ];
    info response;
    inputs = list();
    name = response.get("name");
    start_on = response.get("start_on");
    due_on = response.get("finish_on");
    status = response.get("archived");
    // Convert Unix timestamp to datetime
    inputs.add({"name":"name","label":"TaskList Name","placeholder":"Please Enter the TaskList Name","mandatory":true,"min_length":"0","max_length":"100","type":"text","value":name});
    inputs.add({"name":"hidden","type":"hidden","value":"update|" + tasklist_id});
    if(start_on != null && start_on != "")
    {
        // Check if start_on is already a date string or a timestamp
        if(start_on.isNumber())
        {
            // It's a Unix timestamp, convert it
            start_on = (start_on.toLong() * 1000).toDateTime().toString("yyyy-MM-dd");
        }
        // If it's already a date string, use it as is
        inputs.add({"label":"Start Date","name":"start_on","placeholder":"Choose an Start Date","mandatory":false,"type":"date","value":start_on});
    }
    else
    {
        inputs.add({"label":"Start Date","name":"start_on","placeholder":"Choose an Start Date","mandatory":false,"type":"date"});
    }
    if(due_on != null && due_on != "")
    {
        // Check if due_on is already a date string or a timestamp
        if(due_on.isNumber())
        {
            // It's a Unix timestamp, convert it
            due_on = (due_on.toLong() * 1000).toDateTime().toString("yyyy-MM-dd");
        }
        // If it's already a date string, use it as is
        inputs.add({"label":"End Date","name":"finish_on","placeholder":"Choose an End Date","mandatory":false,"type":"date","value":due_on});
    }
    else
    {
        inputs.add({"label":"End Date","name":"finish_on","placeholder":"Choose an End Date","mandatory":false,"type":"date"});
    }
    inputs.add({"label":"Completed","name":"status","value":status,"type":"toggle"});
    form = {"type":"form","title":"Create Task List","hint":"Fill in the task list details and create a new entry","name":"form","button_label":"Create","actions":{"submit":{"type":"invoke.function","name":"tasklist"}},"inputs":inputs};
    return form;
}
else if(tab_id == "TaskList" && id == "changetasklist")
{
    parameters = Map();
    parameters.put("user_id",user_id);
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/task_lists"
    type :GET
    parameters:parameters
    headers:headers
    connection:"redbooth1"
    ];
    options = list();
    if(response.size() == 0)
    {
        return {"text":"There are no tasklists in this user account","status":"failure","type":"banner"};
    }
    else
    {
        for each  tasklist in response
                {
                    option = Map();
                    id = tasklist.get("id");
                    name = tasklist.get("name");
                    option.put("value",id);
                    option.put("label",name);
                    options.add(option);
                }
        inputs = list();
        inputs.add({"label":"TaskList","name":"tasklist","type":"dynamic_select","placeholder":"Choose a tasklist from the list","multiple":false,"mandatory":true,"options":options});
        inputs.add({"type":"hidden","name":"hidden","value":"changetasklist"});
        form = {"type":"form","title":"Change Task List","name":"form","hint":"Select a tasklist from the options below to switch","button_label":"Submit","actions":{"submit":{"type":"invoke.function","name":"tasklist"}},"inputs":inputs};
        return form;
    }
}
else if(tab_id == "Project" && id.containsIgnoreCase("update"))
{
    info "update";
    splitList = id.toList("|");
    project_id = splitList.get(1);
    info project_id;
    parameter = Map();
    parameter.put("id",project_id);
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/projects/" + project_id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info response;
    inputs = list();
    name = response.get("name");
    inputs.add({"label":"Project","name":"name","placeholder":"Enter the project name","min_length":"0","max_length":"100","mandatory":false,"type":"text","value":name});
    description = "-";
    if(response.get("description") != null && response.get("description") != "")
    {
        description = response.get("description");
    }
    inputs.add({"label":"Description","name":"description","placeholder":"Description for the Project","min_length":"0","max_length":"500","mandatory":false,"type":"textarea","value":description});
    archive = response.get("archived");
    inputs.add({"label":"Archived","name":"archived","value":archive,"type":"toggle","hint":"Indicates whether the project is active or archived"});
    inputs.add({"type":"hidden","name":"hidden","value":"update|" + project_id});
    // start_date = "-";
    // 	if(response.get("start_date")!=null){
    // 		start_date = response.get("start_date");
    // 		inputs.add({"label":"Start Date","name":"start_date","placeholder":"Choose the Date","mandatory":false,"type":"date","value":});
    // 	}
    // inputs.add({"label":"End Date","name":"end_date","placeholder":"Choose the Date","mandatory":false,"type":"date"});
    form = {"type":"form","name":"updateproject","title":"Update Project","hint":"Modify the project details and submit your changes","button_label":"Submit","inputs":inputs,"action":{"type":"invoke.function","name":"project"}};
    return form;
}
else if(tab_id == "TaskList" && id == "changetasklist")
{
    parameter = Map();
    parameter.put("user_id",user_id);
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/task_lists"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    options = list();
    for each  tasklist in response
            {
                option = Map();
                id = tasklist.get("id");
                name = tasklist.get("name");
                option.put("label",name);
                option.put("value",id);
                options.add(option);
            }
    inputs = list();
    inputs.add({"label":"TaskList","name":"task_list_id","placeholder":"Select a tasklist from the list","multiple":false,"mandatory":true,"type":"dynamic_select","options":options});
    inputs.add({"type":"hidden","name":"hidden","value":"changetasklist"});
    form = {"type":"form","title":"Change Default TaskList","name":"switchproject","hint":"Select a tasklist to set as the default in Zoho Cliq","button_label":"Submit","inputs":inputs,"action":{"type":"invoke.function","name":"tasklist"}};
    return form;
}
else if(tab_id == "TaskList" && buttonLabel.containsIgnoreCase("delete") && id.containsIgnoreCase("task"))
{
    splitList = id.toList("|");
    task_id = splitList.get(1);
    url_id = splitList.get(2);
    parameter = Map();
    parameter.put("id",task_id);
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/tasks/" + task_id
    type :DELETE
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info response;
    if(response.get("error") != null)
    {
        return {"text":"The Task will found","status":"failure","type":"banner"};
    }
    header = {"title":"TaskList","navigation":"new","buttons":{{"label":"Change Default Tasklist","type":"invoke.function","name":"project","id":"change"},{"label":"Switch TaskList🔁","type":"invoke.function","name":"project","emotion":"positive","id":"switch"}}};
    elements = list();
    elements.add({"type":"title","text":"TaskList"});
    parameter = Map();
    parameter.put("id",url_id);
    headers = Map();
    headers.put("Content-Type","application/json");
    tasklist = invokeurl
    [
        url :"https://redbooth.com/api/3/task_lists/" + url_id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info tasklist;
    name = tasklist.get("name");
    description = "-";
    start_on = "-";
    if(tasklist.get("start_on") != null && tasklist.get("start_on") != "")
    {
        start_on = tasklist.get("start_on");
    }
    finish_on = "-";
    if(tasklist.get("finish_on") != null && tasklist.get("finish_on") != "")
    {
        finish_on = tasklist.get("finish_on");
    }
    status = "🟢 Active";
    if(tasklist.get("archived") == true)
    {
        status = "🔴 Not Active";
    }
    task_count = tasklist.get("tasks_count");
    completed_task = tasklist.get("archived_tasks_count");
    created_time = tasklist.get("created_at").toLong() * 1000;
    created_at = created_time.toDate().toString("dd MMM yyyy");
    created_time = (tasklist.get("updated_at") * 1000).toLong();
    updated_at = created_time.toDate().toString("dd MMM yyyy, hh:mm a");
    incomplete_task = task_count - completed_task;
    elements.add({"type":"fields","data":{{"Name":name},{"Status":status},{"Total Task":task_count},{"Completed Task":completed_task},{"Incomplete Task":incomplete_task},{"Start Date":start_on},{"End Date":finish_on},{"Created At":created_at},{"Updated At":updated_at}}});
    elements.add({"type":"buttons","buttons":{{"label":"Update","name":"view","type":"invoke.function","id":"update|" + tasklist_id,"emotion":"positive"}}});
    sections = list();
    sections.add({"id":"4","elements":elements});
    elements1 = list();
    elements1.add({"type":"title","text":"Tasks"});
    parameter = Map();
    parameter.put("task_list_id",url_id);
    parameter.put("archived","true,false");
    parameter.put("page","1");
    parameter.put("per_page","25");
    tasks = invokeurl
    [
        url :"https://redbooth.com/api/3/tasks"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info tasks;
    dataList = list();
    for each  task in tasks
            {
                eachData = Map();
                id = task.get("id");
                name = task.get("name");
                eachData.put("title",name);
                eachData.put("description","");
                eachData.put("image_url","https://image2url.com/images/1763821421190-c8f2a4d7-1f57-40c6-8822-1ffec3a37f2e.png");
                buttonList = {{"label":"Delete","type":"invoke.function","name":"view","id":"task|" + id + "|" + url_id,"emotion":"negative"},{"label":"View","type":"invoke.function","name":"view","id":name + "|" + id,"emotion":"positive"}};
                eachData.put("buttons",buttonList);
                dataList.add(eachData);
            }
    elements1.add({"type":"cards","data":dataList,"style":{"view":"gallery","size":"small"}});
    sections.add({"id":"5","elements":elements1});
    parameter = Map();
    parameter.put("task_list_id",url_id);
    parameter.put("per_page","25");
    parameter.put("page","2");
    next_page = invokeurl
    [
        url :"https://redbooth.com/api/3/tasks"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    footer = {"text":"Page 1"};
    if(next_page.size() != 0)
    {
        footer = {"text":"Page 1","buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tab_id + "|2" + url_id}}};
    }
    return {"type":"applet","tabs":tabList,"active_tab":tab_id,"sections":sections,"header":header,"footer":footer};
}
if(buttonLabel.containsIgnoreCase("View") && tab_id == "TaskList")
{
    splitList = target.get("id").toList("|");
    info splitList;
    tasklistname = splitList.get(0);
    id = splitList.get(1);
    header = {"title":tasklistname,"navigation":"continue"};
    elements = list();
    parameter = Map();
    parameter.put("id",id);
    task = invokeurl
    [
        url :"https://redbooth.com/api/3/tasks/" + id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    name = task.get("name");
    description = "-";
    if(task.get("description") != null)
    {
        description = task.get("description");
    }
    status = task.get("status");
    urgent = "✔️";
    if(task.get("urgent") == false)
    {
        urgent = "✖️";
    }
    is_private = "🔒";
    if(task.get("is_private") == false)
    {
        is_private = "🌎";
    }
    due_on = "-";
    if(task.get("due_on") != null)
    {
        due_on = "🗓️" + task.get("due_on");
    }
    assigned_id = "-";
    if(task.get("assigned_id") != null)
    {
        assigned_id = task.get("assigned_id");
    }
    comments_count = task.get("comments_count");
    // Fixed timestamp conversion for task created_at
    created_time = task.get("created_at").toLong() * 1000;
    created_at = created_time.toDate().toString("dd MMM yyyy");
    elements.add({"type":"fields","data":{{"Name":name},{"Description":description},{"Status":status},{"Urgent":urgent},{"Private":is_private},{"Due On":due_on},{"Assigned":assigned_id},{"Comment Count":comments_count},{"Created At":created_at}}});
    elements.add({"type":"text","text":"Comments"});
    sections = list();
    sections.add({"id":"0","elements":elements});
    parameter = Map();
    parameter.put("target_id",id);
    parameter.put("target_type","Task");
    comments = invokeurl
    [
        url :"https://redbooth.com/api/3/comments"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info comments;
    // Create a single list to hold all table rows
    tableRows = list();
    i = 1;
    for each  comment in comments
            {
                body = "-";
                if(comment.get("body") != null)
                {
                    body = comment.get("body");
                }
                else
                {
                    continue;
                }
                if(body.length() > 100)
                {
                    body = body.subString(0,97) + "...";
                }
                // Fixed timestamp conversion for comment due_on/created_at
                due_on = "-";
                if(comment.get("created_at") != null)
                {
                    timestamp = comment.get("created_at");
                    dateTime = timestamp.toLong() * 1000;
                    convertedDate = dateTime.toDateTime();
                    created_at_comment = convertedDate.toString("yyyy-MM-dd");
                    due_on = "🗓️" + created_at_comment;
                }
                updated_at = "-";
                if(comment.get("updated_at") != null)
                {
                    timestamp = comment.get("updated_at");
                    dateTime = timestamp.toLong() * 1000;
                    convertedDate = dateTime.toDateTime();
                    created_at_comment = convertedDate.toString("yyyy-MM-dd");
                    updated_at = "🗓️" + created_at_comment;
                }
                // Fixed timestamp conversion for time_tracking_on
                time_tracking = "🗓️" + comment.get("time_tracking_on");
                minutes = "-";
                if(comment.get("minutes") != null)
                {
                    minutes = comment.get("minutes");
                }
                visibility = "🌎";
                if(comment.get("is_private") == true)
                {
                    visibility = "🔒";
                }
                status = comment.get("status");
                user_id = comment.get("user_id");
                info user_id;
                parameter = Map();
                parameter.put("id",user_id);
                user = invokeurl
                [
                    url :"https://redbooth.com/api/3/users/" + user_id
                type :GET
                parameters:parameter
                headers:headers
                connection:"redbooth1"
                ];
                info user;
                name = user.get("first_name");
                info name;
                // Add this row to the tableRows list
                tableRows.add({"Body":body,"Visibility":visibility,"Status":status,"Minutes":minutes,"Created User":name,"Created At":due_on,"Time Tracking on":time_tracking});
                i = i + 1;
                if(i == 100)
                {
                    break;
                }
            }
    // Create ONE table with all rows after the loop
    if(tableRows.size() > 0)
    {
        elements1 = list();
        elements1.add({"type":"table","headers":{"Body","Visibility","Status","Minutes","Created User","Created At","Time Tracking on"},"rows":tableRows,"style":{"width":{"14","14","14","14","15","14","15"},"text_align":{"center","center","center","center","center","center","center"}}});
        sections.add({"id":"1","elements":elements1});
    }
    return {"type":"applet","tabs":tabList,"active_tab":tab_id,"sections":sections,"header":header};
}
else if(tab_id == "Project" && buttonLabel.containsIgnoreCase("delete") && id.containsIgnoreCase("notes"))
{
    info "done";
    splitList = id.toList("|");
    info splitList;
    note_id = splitList.get(1);
    url_id = splitList.get(2);
    parameter = Map();
    parameter.put("id",note_id);
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/notes/" + note_id
    type :DELETE
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    if(response.get("error") != null)
    {
        return {"text":"No notes were found!","status":"failure","type":"banner"};
    }
    sections = list();
    elements = list();
    headers = Map();
    parameter = Map();
    parameter.put("id",url_id);
    project = invokeurl
    [
        url :"https://redbooth.com/api/3/projects/" + url_id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    // Initialize variables
    projectId = "";
    projectName = "";
    createdAt = "";
    description = "-";
    visibility = false;
    track = false;
    active = false;
    archive = false;
    org_id = project.get("organization_id");
    project_ = project.get("id");
    projectName = project.get("name");
    created_time = project.get("created_at").toLong() * 1000;
    createdAt = created_time.toDate().toString("dd MMM yyyy");
    visibility = project.get("public");
    track = project.get("tracks_time");
    active = project.get("deleted");
    archive = project.get("archived");
    if(project.get("description") != null)
    {
        description = project.get("description");
    }
    track_time = "✖️";
    visible = "🌎 Public";
    status = "🟢 Active";
    if(active == true || archive == true)
    {
        status = "🔴 Not Active";
    }
    if(track)
    {
        track_time = "✔️";
    }
    if(!visibility)
    {
        visible = "🔐 Private";
    }
    header = {"title":"Project","navigation":"continue","buttons":{{"label":"Change Default Project","type":"invoke.function","name":"view","emotion":"positive","id":"changeproject"},{"label":"Switch Project🔁","type":"invoke.function","name":"view","id":"switch"},{"label":"Add Memebers 👥","type":"invoke.function","name":"view","emotion":"negative","id":"addmember|" + org_id + "|" + projectId}}};
    elements.add({"type":"title","text":projectName});
    elements.add({"type":"fields","data":{{"Description":description},{"Created At":createdAt},{"Visibility":visible},{"Track Time":track_time},{"Status":status}}});
    elements.add({"type":"buttons","buttons":{{"label":"Update","name":"view","type":"invoke.function","id":"update|" + project_id,"emotion":"positive"}}});
    sections.add({"id":"1","elements":elements});
    // Task Distribution Chart - OPTIMIZED
    elements1 = list();
    elements1.add({"type":"title","text":"Task Distribution"});
    elements1.add({"type":"subtext","text":"This chart illustrates how tasks are distributed across all tasklists within the project. It provides a visual overview of workload allocation among different areas of work."});
    parameter = Map();
    parameter.put("project_id",url_id);
    // Initialize counters
    total = 0;
    complete = 0;
    data = list();
    // Fetch all task lists
    taskLists = invokeurl
    [
        url :"https://redbooth.com/api/3/task_lists"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    // Check if there are any task lists
    if(taskLists != null && taskLists.size() > 0)
    {
        // Single API call to get ALL tasks for the project
        taskParameter = Map();
        taskParameter.put("project_id",url_id);
        taskParameter.put("archived","true,false");
        allTasks = invokeurl
        [
            url :"https://redbooth.com/api/3/tasks"
        type :GET
        parameters:taskParameter
        headers:headers
        connection:"redbooth1"
        ];
        // Create a map to store task counts per task list
        taskListStats = Map();
        // Initialize stats for each task list
        for each  taskList in taskLists
                {
                    taskListId = taskList.get("id");
                    taskListName = taskList.get("name");
                    taskListStats.put(taskListId,{"name":taskListName,"total":0,"completed":0});
                }
        // Process all tasks in one loop
        if(allTasks != null && allTasks.size() > 0)
        {
            for each  task in allTasks
                    {
                        taskListId = task.get("task_list_id");
                        taskStatus = task.get("status");
                        // Update counters if this task list exists in our map
                        if(taskListStats.containsKey(taskListId))
                        {
                            stats = taskListStats.get(taskListId);
                            stats.put("total",stats.get("total") + 1);
                            if(taskStatus == "resolved")
                            {
                                stats.put("completed",stats.get("completed") + 1);
                                complete = complete + 1;
                            }
                            taskListStats.put(taskListId,stats);
                            total = total + 1;
                        }
                    }
            // Generate chart data from statistics
            for each  taskListId in taskListStats.keys()
            {
                stats = taskListStats.get(taskListId);
                taskListName = stats.get("name");
                totalCount = stats.get("total");
                completedCount = stats.get("completed");
                if(totalCount > 0)
                {
                    maxLen = 17;
                    shortName = if(taskListName.length() > maxLen,taskListName.substring(0,maxLen) + "...",taskListName);
                    completionPercentage = completedCount.toDecimal() / totalCount.toDecimal() * 100;
                    data.add({"label":shortName,"value":completionPercentage.round(0)});
                }
            }
        }
    }
    // Add chart or no data message
    if(data.size() > 0)
    {
        elements1.add({"type":"percentage_chart","styles":{"preview":"doughnut"},"data":data});
    }
    else
    {
        elements1.add({"type":"text","text":"⚠️ No tasks found in any task list."});
    }
    sections.add({"id":"2","elements":elements1});
    // Task Completion Overview Section
    elements2 = list();
    elements2.add({"type":"title","text":"Task Completion Overview"});
    elements2.add({"type":"subtext","text":"This section highlights the completion status of the project's tasks. It illustrates the proportion of completed versus pending to-dos, offering a quick view of current progress and remaining work."});
    // Check if there are any tasks before calculating percentage
    if(total > 0)
    {
        completeTaskValue = complete.toDecimal() / total.toDecimal() * 100;
        todosData = {{"label":"Completed Todo's","value":completeTaskValue.round(0)},{"label":"Incomplete Todo's","value":(100 - completeTaskValue).round(0)}};
        elements2.add({"type":"percentage_chart","styles":{"preview":"semi_doughnut"},"data":todosData});
    }
    else
    {
        elements2.add({"type":"text","text":"⚠️ No tasks found in this project. Please add tasks to view completion statistics."});
    }
    elements2.add({"type":"divider"});
    sections.add({"id":"3","elements":elements2});
    // Notes Section with Edge Case Handling
    elements3 = list();
    elements3.add({"type":"title","text":"Notes for the Project"});
    parameter = Map();
    parameter.put("project_id",url_id);
    parameter.put("per_page","25");
    parameter.put("page","1");
    notes = invokeurl
    [
        url :"https://redbooth.com/api/3/notes"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info notes;
    noteData = list();
    footer = Map();
    // Check if notes exist and is a valid list before processing
    if(notes != null && notes.size() > 0)
    {
        for each  note in notes
                {
                    // Validate note has required fields
                    if(note != null && note.containsKey("id") && note.containsKey("name"))
                    {
                        id = note.get("id");
                        name = note.get("name");
                        // Handle empty or null name
                        if(name == null || name == "")
                        {
                            name = "Untitled Note";
                        }
                        imageMap = Map();
                        imageMap.put("title",name);
                        imageMap.put("image_url","https://image2url.com/images/1763821224376-e7a57894-03a1-43fe-98db-2f3759d76f8b.png");
                        buttonList = {{"label":"Delete","type":"invoke.function","name":"view","id":"notes" + "|" + id + "|" + project_id,"emotion":"negative"},{"label":"View","type":"invoke.function","name":"view","id":name + "|" + id,"emotion":"positive"}};
                        imageMap.put("buttons",buttonList);
                        noteData.add(imageMap);
                    }
                }
    }
    // CRITICAL: Only add cards element if we have actual data
    if(noteData.size() > 0)
    {
        // Only check for next page if we have notes on first page
        parameter = Map();
        parameter.put("per_page","25");
        parameter.put("page","2");
        parameter.put("project_id",url_id);
        next_page = invokeurl
        [
            url :"https://redbooth.com/api/3/notes"
        type :GET
        parameters:parameter
        headers:headers
        connection:"redbooth1"
        ];
        info "Next page size: " + next_page.size();
        // Add pagination footer only if there are more notes
        if(next_page != null && next_page.size() > 0)
        {
            footer = {"text":"Page 1","buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":"Project|2|" + project_id}}};
        }
        // Add the cards element with data
        elements3.add({"type":"cards","data":noteData,"style":{"view":"gallery","size":"small"}});
    }
    else
    {
        // Show empty state message instead of empty cards
        elements3.add({"type":"text","text":"📝 No notes available for this project. Create your first note to get started!"});
    }
    sections.add({"id":"4","elements":elements3});
    return {"type":"applet","tabs":tabList,"active_tab":"Project","sections":sections,"header":header,"footer":footer};
}
//3 tasklist
else if(tab_id == "TaskList")
{
    elements = list();
    elements.add({"type":"title","text":"TaskList"});
    parameter = Map();
    tasklist_id = db.get("list").get(0).get("tasklistid");
    header = {"title":"TaskList","navigation":"new","buttons":{{"label":"Change Default Tasklist","type":"invoke.function","name":"view","id":"changetasklist"},{"label":"Switch TaskList🔁","type":"invoke.function","name":"view","emotion":"positive","id":"switchtasklist"}}};
    parameter.put("id",tasklist_id);
    headers = Map();
    headers.put("Content-Type","application/json");
    tasklist = invokeurl
    [
        url :"https://redbooth.com/api/3/task_lists/" + tasklist_id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info tasklist;
    name = tasklist.get("name");
    description = "-";
    start_on = "-";
    if(tasklist.get("start_on") != null && tasklist.get("start_on") != "")
    {
        start_on = tasklist.get("start_on");
    }
    finish_on = "-";
    if(tasklist.get("finish_on") != null && tasklist.get("finish_on") != "")
    {
        finish_on = tasklist.get("finish_on");
    }
    status = "🟢 Active";
    if(tasklist.get("archived") == true)
    {
        status = "🔴 Not Active";
    }
    task_count = tasklist.get("tasks_count");
    completed_task = tasklist.get("archived_tasks_count");
    created_time = tasklist.get("created_at").toLong() * 1000;
    created_at = created_time.toDate().toString("dd MMM yyyy");
    created_time = (tasklist.get("updated_at") * 1000).toLong();
    updated_at = created_time.toDate().toString("dd MMM yyyy, hh:mm a");
    incomplete_task = task_count - completed_task;
    elements.add({"type":"fields","data":{{"Name":name},{"Status":status},{"Total Task":task_count},{"Completed Task":completed_task},{"Incomplete Task":incomplete_task},{"Start Date":start_on},{"End Date":finish_on},{"Created At":created_at},{"Updated At":updated_at}}});
    elements.add({"type":"buttons","buttons":{{"label":"Update","name":"view","type":"invoke.function","id":"update|" + tasklist_id,"emotion":"positive"}}});
    elements.add({"type":"buttons","buttons":{{"label":"Update","name":"view","type":"invoke.function","id":"update|" + tasklist_id,"emotion":"positive"}}});
    sections = list();
    sections.add({"id":"4","elements":elements});
    elements1 = list();
    elements1.add({"type":"title","text":"Tasks"});
    parameter = Map();
    parameter.put("task_list_id",tasklist_id);
    parameter.put("archived","true,false");
    parameter.put("page","1");
    parameter.put("per_page","25");
    tasks = invokeurl
    [
        url :"https://redbooth.com/api/3/tasks"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info tasks;
    // Check if tasks exist before creating cards
    if(tasks.size() > 0)
    {
        dataList = list();
        for each  task in tasks
                {
                    eachData = Map();
                    id = task.get("id");
                    name = task.get("name");
                    eachData.put("title",name);
                    eachData.put("description","");
                    eachData.put("image_url","https://image2url.com/images/1763821421190-c8f2a4d7-1f57-40c6-8822-1ffec3a37f2e.png");
                    buttonList = {{"label":"Delete","type":"invoke.function","name":"view","id":"task|" + id + "|" + tasklist_id,"emotion":"negative"},{"label":"View","type":"invoke.function","name":"view","id":name + "|" + id,"emotion":"positive"}};
                    eachData.put("buttons",buttonList);
                    dataList.add(eachData);
                }
        elements1.add({"type":"cards","data":dataList,"style":{"view":"gallery","size":"small"}});
    }
    else
    {
        // Show message when no tasks exist
        elements1.add({"type":"text","text":"No tasks were found in this tasklist."});
    }
    sections.add({"id":"5","elements":elements1});
    parameter = Map();
    parameter.put("task_list_id",tasklist_id);
    parameter.put("per_page","25");
    parameter.put("page","2");
    next_page = invokeurl
    [
        url :"https://redbooth.com/api/3/tasks"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    footer = {"text":"Page 1"};
    if(next_page.size() != 0)
    {
        footer = {"text":"Page 1","buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tab_id + "|2|" + tasklist_id}}};
    }
    return {"type":"applet","tabs":tabList,"active_tab":"Project","sections":sections,"header":header,"footer":footer};
}
else if(tab_id == "Project" && id.containsIgnoreCase("switch"))
{
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/projects"
    type :GET
    headers:headers
    connection:"redbooth1"
    ];
    options = list();
    for each  project in response
            {
                option = Map();
                id = project.get("id");
                name = project.get("name");
                option.put("label",name);
                option.put("value",id);
                options.add(option);
            }
    inputs = list();
    inputs.add({"label":"Project","name":"project","placeholder":"Select a project from the list","multiple":false,"mandatory":true,"type":"dynamic_select","options":options});
    inputs.add({"type":"hidden","name":"hidden","value":"switch"});
    form = {"type":"form","title":"Change Default Project","name":"changeproject","hint":"Select a project to set as the default in Zoho Cliq","button_label":"Submit","inputs":inputs,"action":{"type":"invoke.function","name":"project"}};
    return form;
}
else if(tab_id == "Project" && id.containsIgnoreCase("addmember"))
{
    splitList = target.get("id").toList("|");
    info splitList;
    name = splitList.get(0);
    organization_id = splitList.get(1);
    project_id = splitList.get(2);
    parameter = Map();
    parameter.put("organization_id",organization_id);
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/memberships"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info response;
    user_id = List();
    if(response.size() == 0)
    {
        return {"text":"No members found in the organization","status":"failure","type":"banner"};
    }
    options = list();
    for each  user in response
            {
                user_id.add(user.get("user_id"));
            }
    for each  user in user_id
            {
                parameter = Map();
                parameter.put("id",user);
                people = invokeurl
                [
                    url :"https://redbooth.com/api/3/users/" + user
                type :GET
                parameters:parameter
                headers:headers
                connection:"redbooth1"
                ];
                option = Map();
                option.put("value",people.get("id"));
                option.put("label",people.get("username"));
                options.add(option);
            }
    inputs = list();
    inputs.add({"label":"Members","name":"user","placeholder":"Select a member from the list","multiple":false,"mandatory":true,"type":"dynamic_select","options":options});
    inputs.add({"type":"hidden","name":"hidden","value":"addmember|" + project_id});
    inputs.add({"label":"Role","name":"role","placeholder":"Select a role for the member","multiple":false,"mandatory":true,"type":"select","options":{{"value":"admin","label":"Admin"},{"value":"participant","label":"Participant"},{"value":"observer","label":"Observer"}}});
    form = {"type":"form","title":"Add Member to the Project👥","name":"changeproject","hint":"Switch the Project within zoho cliq","button_label":"Submit","inputs":inputs,"action":{"type":"invoke.function","name":"project"}};
    return form;
}
else if(buttonLabel.containsIgnoreCase("view") && tab_id == "Project")
{
    info tab_id;
    splitList = target.get("id").toList("|");
    info splitList;
    notename = splitList.get(0);
    id = splitList.get(1);
    header = {"title":notename,"navigation":"continue"};
    parameter = Map();
    parameter.put("id",id);
    headers = Map();
    headers.put("Content-Type","application/json");
    note = invokeurl
    [
        url :"https://redbooth.com/api/3/notes/" + id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info note;
    name = note.get("name");
    content = "-";
    if(note.get("content") != null)
    {
        content = note.get("content");
    }
    is_private = "✖️";
    if(note.get("is_private") == true)
    {
        is_private = "✔️";
    }
    shared = "✖️";
    if(note.get("shared") == true)
    {
        shared = "✔️";
    }
    created_time = note.get("created_at").toLong() * 1000;
    created_at = created_time.toDate().toString("dd MMM yyyy");
    created_time = (note.get("updated_at") * 1000).toLong();
    updated_at = created_time.toDate().toString("dd MMM yyyy, hh:mm a");
    elements = list();
    elements.add({"type":"fields","data":{{"Name":name},{"Content":content},{"Private":is_private},{"Share":shared},{"Created At":created_at},{"Updated":updated_at}}});
    sections = list();
    sections.add({"id":"3","elements":elements});
    return {"type":"applet","tabs":tabList,"active_tab":tab_id,"sections":sections,"header":header};
}
else if(buttonLabel.containsIgnoreCase("view") && tab_id == "Workspace")
{
    info tab_id;
    splitList = target.get("id").toList("|");
    info splitList;
    user_name = splitList.get(0);
    id = splitList.get(1);
    header = {"title":user_name,"navigation":"continue"};
    parameter = Map();
    parameter.put("id",id);
    user = invokeurl
    [
        url :"https://redbooth.com/api/3/users/" + id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info user;
    profile_avatar_url = user.get("profile_avatar_url");
    first_name = user.get("first_name");
    last_name = "-";
    if(user.get("last_name") != null)
    {
        last_name = user.get("last_name");
    }
    email = "-";
    if(user.get("email") != null)
    {
        email = user.get("email");
    }
    biography = "-";
    if(user.get("biography") != null)
    {
        biography = user.get("biography");
    }
    locale = "-";
    if(user.get("locale") != null)
    {
        locale = user.get("locale");
    }
    notify_tasks = "✖️";
    if(user.get("notify_tasks") != null)
    {
        notify_tasks = "✔️";
    }
    notify_pages = "✖️";
    if(user.get("notify_pages") != null)
    {
        notify_pages = "✔️";
    }
    data = list();
    imageMap = Map();
    imageMap.put("url",profile_avatar_url);
    imageMap.put("description","");
    data.add(imageMap);
    elements = list();
    elements.add({"type":"images","data":data,"style":{"view":"gallery","size":"large"}});
    elements.add({"type":"fields","data":{{"First Name":first_name},{"Last Name":last_name},{"Email":email},{"Biography":biography},{"Locale":locale},{"Notify Task":notify_tasks},{"Notify Notes":notify_pages}}});
    sections = list();
    sections.add({"id":"4","elements":elements});
    return {"type":"applet","tabs":tabList,"active_tab":tab_id,"sections":sections,"header":header};
}
else if(id == "changeproject")
{
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/projects"
    type :GET
    headers:headers
    connection:"redbooth1"
    ];
    options = list();
    for each  project in response
            {
                option = Map();
                id = project.get("id");
                name = project.get("name");
                option.put("label",name);
                option.put("value",id);
                options.add(option);
            }
    inputs = list();
    inputs.add({"label":"Project","name":"project","placeholder":"Select a project from the list","multiple":false,"mandatory":true,"type":"dynamic_select","options":options});
    inputs.add({"type":"hidden","name":"hidden","value":"change"});
    form = {"type":"form","title":"Change Default Project","name":"switchfiles","hint":"Select a project to set as the default for files in Zoho Cliq","button_label":"Submit","inputs":inputs,"action":{"type":"invoke.function","name":"files"}};
    return form;
}
else if(tab_id == "Files" || "id" == "filechange")
{
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/projects"
    type :GET
    headers:headers
    connection:"redbooth1"
    ];
    options = list();
    for each  project in response
            {
                option = Map();
                id = project.get("id");
                name = project.get("name");
                option.put("label",name);
                option.put("value",id);
                options.add(option);
            }
    inputs = list();
    inputs.add({"label":"Project","name":"project","placeholder":"Choose a project from the list","multiple":false,"mandatory":true,"type":"dynamic_select","options":options});
    inputs.add({"type":"hidden","name":"hidden","value":"filechange"});
    form = {"type":"form","title":"Change Default Project","name":"switchproject","hint":"Select a project to set as your default in Zoho Cliq.","button_label":"Submit","inputs":inputs,"action":{"type":"invoke.function","name":"files"}};
    return form;
}
return Map();
