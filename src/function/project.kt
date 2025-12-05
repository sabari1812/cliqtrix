
query = Map();
query.put("criteria","userid==" + user.get("id"));
db = zoho.cliq.getRecords("redboothdb",query);
response = Map();
formValues = form.get("values");
action = formValues.get("hidden");
info action;
parameters = Map();
headers = Map();
headers.put("Content-Type","application/json");
response = Map();
bot = Map();
bot.put("name","RedBooth Bot");
bot.put("image","https://shorturl.at/1VnOv");
response.put("bot",bot);
card = Map();
card.put("title","Project");
card.put("thumbnail","https://shorturl.at/1VnOv");
card.put("theme","modern-inline");
response.put("card",card);
if(action.contains("project"))
{
    org_id = formValues.get("dynamic_select").get("value");
    project_name = formValues.get("projectname");
    description = formValues.get("description");
    info org_id + project_name;
    parameters.put("name",project_name);
    parameters.put("description",description);
    parameters.put("organization_id",org_id);
    response_url = invokeurl
    [
        url :"https://redbooth.com/api/3/projects"
    type :POST
    parameters:parameters
    headers:headers
    connection:"redbooth1"
    ];
    info response_url;
    if(response_url.get("id") != null)
    {
        // Success: Project created
        projectName = response_url.get("name");
        projectId = response_url.get("id");
        slidesList = list();
        // Success message slide
        successSlide = Map();
        successSlide.put("type","text");
        successSlide.put("title","🎉 Project Created Successfully!");
        successSlide.put("data","Congratulations!📋 Your project '" + projectName + "' has been successfully created and is now ready for collaboration.\n✨ Status: Active\n🚀 Ready to start tracking progress");
        // Add action buttons
        buttonsList = list();
        viewButton = Map();
        viewButton.put("label","View More");
        viewButton.put("type","+");
        viewAction = Map();
        viewAction.put("type","invoke.function");
        viewData = Map();
        viewData.put("name","ViewContent");
        viewAction.put("data",viewData);
        viewButton.put("action",viewAction);
        key = "project|" + projectId;
        viewButton.put("key",key);
        buttonsList.add(viewButton);
        successSlide.put("buttons",buttonsList);
        slidesList.add(successSlide);
        response.put("slides",slidesList);
        response.put("text","✅ Successfully created project: " + projectName);
        return response;
    }
    else
    {
        // Error: Project creation failed
        errorMessage = response_url.get("error").get("message");
        slidesList = list();
        // Error message slide
        errorSlide = Map();
        errorSlide.put("type","text");
        errorSlide.put("title","❌ Unable to Create Project");
        errorSlide.put("data","Something went wrong:\n\n" + errorMessage + "\n\nPlease verify your information and try again.");
        slidesList.add(errorSlide);
        response.put("slides",slidesList);
        response.put("text","We encountered an issue while creating your project");
        return response;
    }
}
else if(action.containsIgnoreCase("addmember"))
{
    splitList = action.toList("|");
    project_id = splitList.get(1);
    user_id = formValues.get("user").get("value");
    role = formValues.get("role").get("value");
    info role;
    parameter = Map();
    parameter.put("project_id",project_id);
    parameter.put("role",role);
    parameter.put("user_id",user_id);
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/people"
    type :POST
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info response;
    if(response.get("error") != null)
    {
        error = response.get("error").get("message");
        return {"text":"There is some! " + error,"status":"failure","type":"banner"};
    }
    else
    {
        return {"text":"Successfully Invitited","status":"success","type":"banner"};
    }
}
else if(action.containsIgnoreCase("update"))
{
    splitList = action.toList("|");
    project_id = splitList.get(1);
    name = formValues.get("name");
    description = formValues.get("description");
    archive = formValues.get("archive");
    parameters = Map();
    parameters.put("id",project_id);
    parameters.put("name",name);
    parameters.put("description",description);
    parameters.put("arhive",archive);
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/projects/" + project_id
    type :PUT
    parameters:parameters
    headers:headers
    connection:"redbooth1"
    ];
    tabList = {{"label":"WorkSpace","id":"Workspace"},{"label":"Project","id":"Project"},{"label":"TaskList","id":"TaskList"},{"label":"Files","id":"Files"},{"label":"Activity","id":"Activity"}};
    info project_id;
    parameter = Map();
    parameter.put("id",project_id);
    project = invokeurl
    [
        url :"https://redbooth.com/api/3/projects/" + project_id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    elements = list();
    sections = list();
    tabId = "Project";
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
    projectId = project.get("id");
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
    header = {"title":"Project","navigation":"new","buttons":{{"label":"Change Default Project","type":"invoke.function","name":"view","emotion":"positive","id":"changeproject"},{"label":"Switch Project🔁","type":"invoke.function","name":"view","id":"switch"},{"label":"Add Memebers 👥","type":"invoke.function","name":"view","emotion":"negative","id":"addmember|" + org_id + "|" + projectId}}};
    elements.add({"type":"title","text":projectName});
    elements.add({"type":"fields","data":{{"Description":description},{"Created At":createdAt},{"Visibility":visible},{"Track Time":track_time},{"Status":status}}});
    elements.add({"type":"buttons","buttons":{{"label":"Update","name":"view","type":"invoke.function","id":"update|" + project_id,"emotion":"positive"}}});
    sections.add({"id":"1","elements":elements});
    // Task Distribution Chart - OPTIMIZED
    elements1 = list();
    elements1.add({"type":"title","text":"Task Distribution"});
    elements1.add({"type":"subtext","text":"This chart illustrates how tasks are distributed across all tasklists within the project. It provides a visual overview of workload allocation among different areas of work."});
    parameter = Map();
    parameter.put("project_id",project_id);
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
        taskParameter.put("project_id",project_id);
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
    parameter.put("project_id",project_id);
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
        parameter.put("project_id",project_id);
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
//switch
else if(action.containsIgnoreCase("switch"))
{
    tabList = {{"label":"WorkSpace","id":"Workspace"},{"label":"Project","id":"Project"},{"label":"TaskList","id":"TaskList"},{"label":"Files","id":"Files"},{"label":"Activity","id":"Activity"}};
    sections = list();
    elements = list();
    headers = Map();
    headers.put("Content-Type","application/json");
    project_id = formValues.get("project").get("value");
    parameter = Map();
    parameter.put("id",project_id);
    project = invokeurl
    [
        url :"https://redbooth.com/api/3/projects/" + project_id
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
    projectId = project.get("id");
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
    header = {"title":"Project","navigation":"new","buttons":{{"label":"Change Default Project","type":"invoke.function","name":"view","emotion":"positive","id":"changeproject"},{"label":"Switch Project🔁","type":"invoke.function","name":"project","id":"createproject"},{"label":"Add Memebers 👥","type":"invoke.function","name":"view","emotion":"negative","id":"addmember|" + org_id + "|" + projectId}}};
    elements.add({"type":"title","text":projectName});
    elements.add({"type":"fields","data":{{"Description":description},{"Created At":createdAt},{"Visibility":visible},{"Track Time":track_time},{"Status":status}}});
    elements.add({"type":"buttons","buttons":{{"label":"Update","name":"view","type":"invoke.function","id":"update|" + project_id,"emotion":"positive"}}});
    sections.add({"id":"1","elements":elements});
    // Task Distribution Chart - OPTIMIZED
    elements1 = list();
    elements1.add({"type":"title","text":"Task Distribution"});
    elements1.add({"type":"subtext","text":"This chart illustrates how tasks are distributed across all tasklists within the project. It provides a visual overview of workload allocation among different areas of work."});
    parameter = Map();
    parameter.put("project_id",project_id);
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
        taskParameter.put("project_id",project_id);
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
    parameter.put("project_id",project_id);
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
        parameter.put("project_id",project_id);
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
else if(action.containsIgnoreCase("change"))
{
    tabList = {{"label":"WorkSpace","id":"Workspace"},{"label":"Project","id":"Project"},{"label":"TaskList","id":"TaskList"},{"label":"Files","id":"Files"},{"label":"Activity","id":"Activity"}};
    sections = list();
    elements = list();
    headers = Map();
    headers.put("Content-Type","application/json");
    project_id = formValues.get("project").get("value");
    query = Map();
    query.put("criteria","userid==" + user.get("id"));
    db = zoho.cliq.getRecords("redboothdb",query);
    record_id = db.get("list").get(0).get("id");
    workspace_id = response.get("id");
    values_map = Map();
    values_map.put("projectid",project_id);
    db = zoho.cliq.updateRecord("redboothdb",record_id,values_map);
    info db;
    info project_id;
    parameter = Map();
    parameter.put("id",project_id);
    project = invokeurl
    [
        url :"https://redbooth.com/api/3/projects/" + project_id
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
    projectId = project.get("id");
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
    header = {"title":"Project","navigation":"new","buttons":{{"label":"Change Default Project","type":"invoke.function","name":"view","emotion":"positive","id":"changeproject"},{"label":"Switch Project🔁","type":"invoke.function","name":"project","id":"createproject"},{"label":"Add Memebers 👥","type":"invoke.function","name":"projectwidget","emotion":"negative","id":"addmember|" + org_id + "|" + projectId}}};
    elements.add({"type":"title","text":projectName});
    elements.add({"type":"fields","data":{{"Description":description},{"Created At":createdAt},{"Visibility":visible},{"Track Time":track_time},{"Status":status}}});
    elements.add({"type":"buttons","buttons":{{"label":"Update","name":"view","type":"invoke.function","id":"update|" + project_id,"emotion":"positive"}}});
    sections.add({"id":"1","elements":elements});
    // Task Distribution Chart - OPTIMIZED
    elements1 = list();
    elements1.add({"type":"title","text":"Task Distribution"});
    elements1.add({"type":"subtext","text":"This chart illustrates how tasks are distributed across all tasklists within the project. It provides a visual overview of workload allocation among different areas of work."});
    parameter = Map();
    parameter.put("project_id",project_id);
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
        taskParameter.put("project_id",project_id);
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
    parameter.put("project_id",project_id);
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
        parameter.put("project_id",project_id);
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
else
{
    response = Map();
    bot = Map();
    bot.put("name","RedBooth Bot");
    bot.put("image","https://i.imgur.com/ZSIOsEj.png");
    response.put("bot",bot);
    card = Map();
    card.put("theme","modern-inline");
    response.put("card",card);
    response.put("text","⚠️ Oops! Something went wrong. 😔 Please try again later");
    return response;
}
return response;
