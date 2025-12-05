
try
{
    headers = Map();
    headers.put("Content-Type","application/json");
    query = Map();
    query.put("criteria","userid==" + user.get("id"));
    db = zoho.cliq.getRecords("redboothdb",query);
    if(db.get("status") == "SUCCESS")
    {
        if(db.get("list").size() == 0)
        {
            // Fetch Redbooth account info
            response = invokeurl
            [
                url :"https://redbooth.com/api/3/me"
            type :GET
            headers:headers
            connection:"redbooth1"
            ];
            info response;
            // Extract account details (adjust based on actual API response)
            account_id = response.get("id");
            info account_id;
            if(account_id == "")
            {
                // No account found - prompt user
                response = Map();
                bot = Map();
                bot.put("name","Redbooth Bot");
                bot.put("image","https://i.imgur.com/your-redbooth-icon.png");
                response.put("bot",bot);
                buttonsList = list();
                buttonsList0 = Map();
                buttonsList0.put("label","Create Account");
                buttonsList0.put("type","+");
                action = Map();
                action.put("type","open.url");
                data = Map();
                data.put("web","https://redbooth.com/");
                action.put("data",data);
                buttonsList0.put("action",action);
                buttonsList.add(buttonsList0);
                response.put("buttons",buttonsList);
                response.put("text","Hey " + user.get("first_name") + "! You don't have any Redbooth account associated with your profile.");
                return response;
            }
            else
            {
                values = Map();
                values.put("userid",user.get("id"));
                values.put("accountid",account_id);
                db = zoho.cliq.createRecord("redboothdb",values);
                info db;
            }
        }
    }
    //add organization id to the database
    db = zoho.cliq.getRecords("redboothdb",query);
    record_id = db.get("list").get(0).get("id");
    account_id = db.get("list").get(0).get("accountid");
    if(db.get("list").get(0).get("organizationid") == 0)
    {
        responses = invokeurl
        [
            url :"https://redbooth.com/api/3/organizations"
        type :GET
        headers:headers
        connection:"redbooth1"
        ];
        info responses;
        for each  response in responses
                {
                    workspace_id = response.get("id");
                    values_map = Map();
                    values_map.put("organizationid",workspace_id);
                    db = zoho.cliq.updateRecord("redboothdb",record_id,values_map);
                    info db;
                    break;
                }
    }
    //add project id to the database
    db = zoho.cliq.getRecords("redboothdb",query);
    if(db.get("list").get(0).get("projectid") == 0)
    {
        parameter = Map();
        parameter.put("user_id",account_id);
        projects = invokeurl
        [
            url :"https://redbooth.com/api/3/projects"
        type :GET
        parameters:parameter
        headers:headers
        connection:"redbooth1"
        ];
        for each  project in projects
                {
                    project_id = project.get("id");
                    values_map = Map();
                    values_map.put("projectid",project_id);
                    db = zoho.cliq.updateRecord("redboothdb",record_id,values_map);
                    info db;
                    break;
                }
    }
    //add tasklist id to the database
    db = zoho.cliq.getRecords("redboothdb",query);
    if(db.get("list").get(0).get("tasklistid") == 0)
    {
        parameter = Map();
        parameter.put("user_id",account_id);
        tasklists = invokeurl
        [
            url :"https://redbooth.com/api/3/task_lists"
        type :GET
        parameters:parameter
        headers:headers
        connection:"redbooth1"
        ];
        info tasklists;
        for each  tasklist in tasklists
                {
                    tasklist_id = tasklist.get("id");
                    values_map = Map();
                    values_map.put("tasklistid",tasklist_id);
                    db = zoho.cliq.updateRecord("redboothdb",record_id,values_map);
                    info db;
                    break;
                }
    }
    footer = Map();
    tabList = {{"label":"WorkSpace","id":"Workspace"},{"label":"Project","id":"Project"},{"label":"TaskList","id":"TaskList"},{"label":"Files","id":"Files"},{"label":"Activity","id":"Activity"}};
    tabId = "Workspace";
    if(target.containKey("id"))
    {
        tabId = target.get("id");
    }
    if(tabId == "Workspace")
    {
        query_map = Map();
        criteria_string = "userid==" + user.get("id");
        query_map.put("criteria",criteria_string);
        response_db = zoho.cliq.getRecords("redboothdb",query_map);
        id = response_db.get("list").get(0).get("organizationid");
        info id;
        if(id == 0)
        {
            return {"type":"applet","data_type":"info","tabs":tabList,"info":{"title":"You currently don’t have any workspace in your account. Please create one to get started","description":"Workspace help you manage projects, tasks, and teams efficiently. Create one to get started.","image_url":"https://shorturl.at/1VnOv"},"active_tab":tabId};
        }
        parameter = Map();
        parameter.put("id",id);
        workspace = invokeurl
        [
            url :"https://redbooth.com/api/3/organizations/" + id
        type :GET
        parameters:parameter
        headers:headers
        connection:"redbooth1"
        ];
        info workspace;
        // Initialize variables
        workspaceId = "";
        title = "";
        description = "-";
        createdAt = "";
        updatedAt = "";
        totalMembers = 0;
        totalProject = 0;
        workspaceId = workspace.get("id");
        title = workspace.get("name");
        if(workspace.get("description") != null)
        {
            description = workspace.get("description");
        }
        created_time = workspace.get("created_at").toLong() * 1000;
        createdAt = created_time.toDate().toString("dd MMM yyyy");
        created_time = (workspace.get("updated_at") * 1000).toLong();
        updatedAt = created_time.toDate().toString("dd MMM yyyy, hh:mm a");
        totalMembers = workspace.get("used_users");
        totalProject = workspace.get("used_projects");
        header = {"title":"Workspace🏢","navigation":"new","buttons":{{"label":"Switch Default Workspace","type":"invoke.function","name":"workspacewidget","id":"changeworkspace","emotion":"positive"},{"label":"Switch WorkSpace 🔁","type":"invoke.function","name":"workspacewidget","id":"switch"},{"label":"Add Memeber 👥","type":"invoke.function","name":"workspacewidget","emotion":"positive","id":"addmember|" + workspaceId}}};
        if(workspace == null)
        {
            return {"type":"applet","data_type":"info","tabs":tabList,"info":{"title":"No workspace found. Create one to start.","description":"Workspaces help you manage projects, tasks, and teams efficiently. Create one to get started.","image_url":"https://shorturl.at/1VnOv"},"active_tab":tabId};
        }
        else
        {
            elements = list();
            sections = list();
            elements.add({"type":"fields","data":{{"Title":title},{"Description":description},{"Total Members":totalMembers},{"Total Projects":totalProject},{"Created At":createdAt},{"Updated At":updatedAt}}});
            elements.add({"type":"buttons","buttons":{{"label":"Edit","type":"invoke.function","name":"workspacewidget","emotion":"positive","id":"edit|" + workspaceId}}});
            elements.add({"type":"divider"});
            elements1 = list();
            elements1.add({"type":"title","text":"People's"});
            parameter = Map();
            parameter.put("organization_id",id);
            parameter.put("per_page","25");
            page = 1;
            parameter.put("page",page);
            users = invokeurl
            [
                url :"https://redbooth.com/api/3/users"
            type :GET
            parameters:parameter
            headers:headers
            connection:"redbooth1"
            ];
            data = list();
            for each  people in users
                    {
                        imageMap = Map();
                        userId = people.get("id");
                        first_name = people.get("first_name");
                        last_name = people.get("last_name");
                        imageMap.put("title",first_name + " " + last_name);
                        imageMap.put("image_url",people.get("profile_avatar_url"));
                        buttonList = {{"label":"View","type":"invoke.function","name":"view","id":title + "|" + userId,"emotion":"positive"}};
                        imageMap.put("buttons",buttonList);
                        data.add(imageMap);
                    }
            elements1.add({"type":"cards","data":data,"style":{"view":"gallery","size":"small"}});
            sections.add({"id":"1","elements":elements});
            sections.add({"id":"2","elements":elements1});
            todos_url = "";
            parameter = Map();
            parameter.put("organization_id",id);
            parameter.put("per_page","25");
            parameter.put("page","2");
            next_page = invokeurl
            [
                url :"https://redbooth.com/api/3/users"
            type :GET
            parameters:parameter
            headers:headers
            connection:"redbooth1"
            ];
            footer = {"text":"Page 1"};
            if(next_page.size() != 0)
            {
                footer = {"text":"Page 1","buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|2|" + id}}};
            }
            return {"type":"applet","tabs":tabList,"active_tab":"Workspace","sections":sections,"header":header,"footer":footer};
        }
    }
    //tab 2 project
    else if(tabId == "Project")
    {
        sections = list();
        elements = list();
        headers = Map();
        headers.put("Content-Type","application/json");
        project_id = db.get("list").get(0).get("projectid");
        if(project_id == 0)
        {
            return {"type":"applet","data_type":"info","tabs":tabList,"info":{"title":"No projects found. Create one to start.","description":"Projects help you organize tasks, collaborate with your team, and track progress efficiently. Create a project to get started.","image_url":"https://shorturl.at/1VnOv"},"active_tab":tabId};
        }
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
        if(project.size() == 0)
        {
            return {"type":"applet","data_type":"info","tabs":tabList,"info":{"title":"No files attached in this project.","description":"Files help you share important documents and resources with your team. Attach files to keep everything organized and accessible.","image_url":"https://shorturl.at/1VnOv","button":{"label":"Configure Default Project","type":"invoke.function","name":"view","emotion":"positive","id":"changeproject"}},"active_tab":tabId};
        }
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
        created_at = created_time.toDate().toString("dd MMM yyyy");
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
        header = {"title":"Project💻","navigation":"new","buttons":{{"label":"Change Default Project","type":"invoke.function","name":"view","emotion":"positive","id":"changeproject"},{"label":"Switch Project🔁","type":"invoke.function","name":"view","id":"switch"},{"label":"Add Memebers 👥","type":"invoke.function","name":"view","emotion":"negative","id":"addmember|" + org_id + "|" + projectId}}};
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
    //3 tasklist
    else if(tabId == "TaskList")
    {
        elements = list();
        elements.add({"type":"title","text":"TaskList"});
        parameter = Map();
        tasklist_id = db.get("list").get(0).get("tasklistid");
        header = {"title":"TaskList📋","navigation":"new","buttons":{{"label":"Change Default Tasklist","type":"invoke.function","name":"view","id":"changetasklist"},{"label":"Switch TaskList🔁","type":"invoke.function","name":"view","emotion":"positive","id":"switchtasklist"}}};
        if(tasklist_id == 0)
        {
            return {"type":"applet","data_type":"info","tabs":tabList,"info":{"title":"No task lists found. Create one to start.","description":"Task lists help you organize and manage your tasks efficiently. Create a task list to track your work and collaborate with your team.","image_url":"https://shorturl.at/1VnOv"},"active_tab":tabId};
        }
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
        if(tasklist.size() == 0)
        {
            return {"type":"applet","data_type":"info","tabs":tabList,"info":{"title":"No task lists found. Create one to start.","description":"Task lists help you organize and manage your tasks efficiently. Create a task list to track your work and collaborate with your team.","image_url":"https://shorturl.at/1VnOv","button":{"label":"Configure Default Tasklist","type":"invoke.function","name":"view","emotion":"positive","id":"changetasklist"}},"active_tab":tabId};
        }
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
            elements1.add({"type":"text","text":"No tasks found in this task list."});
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
            footer = {"text":"Page 1","buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|2|" + tasklist_id}}};
        }
        return {"type":"applet","tabs":tabList,"active_tab":tabId,"sections":sections,"header":header,"footer":footer};
    }
    //tab 4
    else if(tabId == "Files")
    {
        project_id = db.get("list").get(0).get("projectid");
        header = {"title":"File 🗂️","navigation":"new","buttons":{{"label":"Switch Project🔁","type":"invoke.function","name":"view","emotion":"positive","id":"filechange"}}};
        elements = list();
        elements.add({"type":"title","text":"Files"});
        parameter = Map();
        parameter.put("project_id",project_id);
        parameter.put("type","file");
        parameter.put("page","1");
        parameter.put("per_page","25");
        headers = Map();
        headers.put("Content-Type","application/json");
        files = invokeurl
        [
            url :"https://redbooth.com/api/3/files"
        type :GET
        parameters:parameter
        headers:headers
        connection:"redbooth1"
        ];
        info files;
        sections = list();
        url = "https://shorturl.at/t7ZS0";
        i = 0;
        if(files.size() == 0)
        {
            return {"type":"applet","data_type":"info","tabs":tabList,"info":{"title":"No files attached in this project.","description":"Files help you share important documents and resources with your team. Attach files to keep everything organized and accessible.","image_url":"https://shorturl.at/1VnOv","button":{"label":"Configure Default Project","type":"invoke.function","name":"view","emotion":"positive","id":"changeproject"}},"active_tab":tabId};
        }
        for each  file in files
                {
                    elements = list();
                    id = file.get("id");
                    is_previewable = file.get("is_previewable");
                    elements.add({"type":"images","style":{"view":"gallery","size":"medium"},"data":{{"url":url,"description":""}}});
                    elements.add({"type":"buttons","buttons":{{"label":"Download","type":"open.url","url":"https://redbooth.com/api/3/files/" + id + "/download","emotion":"negative"},{"label":"View","type":"open.url","url":"https://redbooth.com/api/3/files/" + id + "/preview","emotion":"positive"}}});
                    sections.add({"id":i.toString(),"elements":elements});
                    i = i + 1;
                }
        parameter = Map();
        parameter.put("project_id",project_id);
        parameter.put("page","2");
        parameter.put("per_page","25");
        next_page = invokeurl
        [
            url :"https://redbooth.com/api/3/files"
        type :GET
        parameters:parameter
        headers:headers
        connection:"redbooth1"
        ];
        footer = {"text":"Page 1"};
        if(next_page.size() != 0)
        {
            footer = {"text":"Page 1","buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|2|" + project_id}}};
        }
        return {"type":"applet","tabs":tabList,"active_tab":tabId,"sections":sections,"header":header,"footer":footer};
    }
    else if(tabId == "Activity")
    {
        sections = list();
        header = {"title":"Workspace Activities🕒","navigation":"new","buttons":{{"label":"Choose Options","type":"invoke.function","name":"view","emotion":"positive","id":"activity"}}};
        query_map = Map();
        criteria_string = "userid==" + user.get("id");
        query_map.put("criteria",criteria_string);
        response_db = zoho.cliq.getRecords("redboothdb",query_map);
        project_id = response_db.get("list").get(0).get("projectid");
        organization_id = response_db.get("list").get(0).get("organizationid");
        if(organization_id == 0)
        {
            return {"type":"applet","data_type":"info","tabs":tabList,"info":{"title":"No activities found. Create one to start.","description":"Activities help you track your actions, progress, and team collaboration efficiently. Create a workspace to stay organized and on top of your work.","image_url":"https://shorturl.at/1VnOv"},"active_tab":tabId};
        }
        headers = Map();
        headers.put("Content-Type","application/json");
        // 🔹 Fetch Redbooth activities
        parameter = Map();
        parameter.put("organization_id",organization_id);
        parameter.put("per_page","18");
        parameter.put("page","1");
        response = invokeurl
        [
            url :"https://redbooth.com/api/3/activities"
        type :GET
        parameters:parameter
        headers:headers
        connection:"redbooth1"
        ];
        info response;
        i = 0;
        for each  activity_map in response
                {
                    target_type = ifnull(activity_map.get("target_type"),"Unknown");
                    action = ifnull(activity_map.get("action"),"Unknown");
                    title = ifnull(activity_map.get("title"),"-");
                    body = ifnull(activity_map.get("body"),"-");
                    due_on = ifnull(activity_map.get("due_on"),"-");
                    urgent = ifnull(activity_map.get("urgent"),"-");
                    created_time = "-";
                    if(activity_map.containKey("created_at"))
                    {
                        try
                        {
                            created_time = (activity_map.get("created_at") * 1000).toLong();
                            created_time = created_time.toDate().toString("dd MMM yyyy, hh:mm a");
                        }
                        catch (timeErr)
                        {
                            created_time = "-";
                        }
                    }
                    if(body.length() >= 47)
                    {
                        body = body.subString(0,47) + "...";
                    }
                    elements = list();
                    if(title.length() > 95)
                    {
                        title = title.subString(0,93) + "...";
                    }
                    if(urgent == false)
                    {
                        urgent = "✖️";
                    }
                    else
                    {
                        urgent = "✔️";
                    }
                    elements.add({"type":"title","text":"📌 " + title});
                    elements.add({"type":"fields","data":{{"Target Type":target_type},{"Action":action},{"Created At":created_time},{"Body":body},{"Due on":due_on},{"Urgent":urgent}},"style":{"short":true}});
                    sections.add({"id":i.toString(),"elements":elements});
                    i = i + 1;
                }
        parameter = Map();
        parameter.put("organization_id",organization_id);
        parameter.put("per_page","18");
        parameter.put("page","2");
        next_page = invokeurl
        [
            url :"https://redbooth.com/api/3/activities"
        type :GET
        parameters:parameter
        headers:headers
        connection:"redbooth1"
        ];
        page = 1;
        info next_page;
        footer = {"text":"Page 1"};
        if(next_page.size() != 0)
        {
            footer = {"text":"Page 1","buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|2|" + organization_id}}};
        }
        return {"type":"applet","tabs":tabList,"active_tab":tabId,"sections":sections,"header":header,"footer":footer};
    }
}
catch (e)
{
    info e;
    return {"type":"applet","data_type":"info","tabs":tabList,"info":{"title":"Oops! You've Hit the Fun Limit! 🎢","description":"Looks like you've reached the maximum number of calls for now. Take a break, grab a coffee ☕, and come back later for more fun and productivity! 🚀","image_url":"https://shorturl.at/1VnOv"},"active_tab":"Project"};
}
return Map();
