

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
card.put("title","Comment");
card.put("thumbnail","https://shorturl.at/1VnOv");
card.put("theme","modern-inline");
response.put("card",card);
if(action == "tasklist")
{
    info "create";
    project_id = formValues.get("project").get("value");
    tasklist_name = formValues.get("name");
    start_date = formValues.get("start_on");
    end_date = formValues.get("finish_on");
    archive = formValues.get("status");
    info project_id;
    parameters.put("project_id",project_id);
    parameters.put("name",tasklist_name);
    parameters.put("archived",archive);
    info start_date;
    if(start_date != null && start_date != "")
    {
        parameters.put("start_on",start_date);
    }
    if(end_date != null && end_date != "")
    {
        parameters.put("finish_on",end_date);
    }
    response_url = invokeurl
    [
        url :"https://redbooth.com/api/3/task_lists"
    type :POST
    parameters:parameters
    headers:headers
    connection:"redbooth1"
    ];
    info response_url;
    if(response_url.get("id") != null)
    {
        // Success: Tasklist created
        name = response_url.get("name");
        id = response_url.get("id");
        project_id = response_url.get("project_id");
        created_at = response_url.get("created_at");
        // === Fetch Project Name ===
        projectName = "Unknown Project";
        try
        {
            projectResponse = invokeurl
            [
                url :"https://redbooth.com/api/3/projects/" + project_id
            type :GET
            headers:{"Content-Type":"application/json"}
            connection:"redbooth1"
            ];
            projectName = ifnull(projectResponse.get("name"),"Unknown Project");
        }
        catch (e)
        {
            projectName = "Unknown Project";
        }
        // Format date
        created_timestamp = created_at.toLong() * 1000;
        created_date = created_timestamp.toTime().toString("MMM dd, yyyy");
        // Build response with modern card structure
        response = Map();
        // === Card Header ===
        card = Map();
        card.put("title","📋 Tasklist Created");
        card.put("theme","modern-inline");
        response.put("card",card);
        // === Slides ===
        slidesList = list();
        // --- Single Slide: Compact Info ---
        infoSlide = Map();
        infoSlide.put("type","text");
        if(name.length() > 90)
        {
            name = name.subString(0,90);
        }
        infoSlide.put("title","✨ Title: " + name);
        infoContent = "**Project:** " + projectName + "\n" + "**Created:** " + created_date;
        infoSlide.put("data",infoContent);
        // Add View More button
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
        viewButton.put("key","list|" + id);
        buttonsList.add(viewButton);
        infoSlide.put("buttons",buttonsList);
        slidesList.add(infoSlide);
        // Add slides to response
        response.put("slides",slidesList);
        // Short main text
        response.put("text","✅ Tasklist created: " + name);
        return response;
    }
    else
    {
        // Error: Tasklist creation failed
        errorMessage = "Unable to create tasklist";
        if(response_url.containKey("error"))
        {
            errorDetail = response_url.get("error");
            if(errorDetail.containKey("message"))
            {
                errorMessage = errorDetail.get("message");
            }
        }
        // Build error response
        response = Map();
        // === Card Header ===
        card = Map();
        card.put("title","❌ Creation Failed");
        card.put("theme","modern-inline");
        response.put("card",card);
        // === Slides ===
        slidesList = list();
        // --- Error Slide ---
        errorSlide = Map();
        errorSlide.put("type","text");
        errorSlide.put("title","⚠️ Error");
        errorSlide.put("data",errorMessage);
        slidesList.add(errorSlide);
        // Add slides to response
        response.put("slides",slidesList);
        // Short error text
        response.put("text","❌ Tasklist creation failed");
        return response;
    }
}
else if(action.containsIgnoreCase("update"))
{
    info "update";
    splitList = action.toList("|");
    tasklist_id = splitList.get(1);
    name = formValues.get("name");
    start_on = formValues.get("start_on");
    due_on = formValues.get("finish_on");
    status = formValues.get("status");
    parameters = Map();
    parameters.put("name",name);
    parameters.put("id",tasklist_id);
    if(start_on != null && start_on != "")
    {
        parameters.put("start_on",start_on);
    }
    if(due_on != null && due_on != "")
    {
        parameters.put("finish_on",due_on);
    }
    parameters.put("archived",status);
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/task_lists/" + tasklist_id
    type :PUT
    parameters:parameters
    headers:headers
    connection:"redbooth1"
    ];
    info response;
    if(response.get("id") != null)
    {
        tabList = {{"label":"WorkSpace","id":"Workspace"},{"label":"Project","id":"Project"},{"label":"TaskList","id":"TaskList"},{"label":"Files","id":"Files"},{"label":"Activity","id":"Activity"}};
        elements = list();
        elements.add({"type":"title","text":"TaskList"});
        parameter = Map();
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
            footer = {"text":"Page 1","buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":"TaskList" + "|2|" + tasklist_id}}};
        }
        return {"type":"applet","tabs":tabList,"active_tab":"TaskList","sections":sections,"header":header,"footer":footer};
    }
    else
    {
        return {"text":"Something went wrong! the problem occured ","status":"failure","type":"banner"};
    }
}
else if(action == "changetasklist" || action == "switchtasklist")
{
    tabList = {{"label":"WorkSpace","id":"Workspace"},{"label":"Project","id":"Project"},{"label":"TaskList","id":"TaskList"},{"label":"Files","id":"Files"},{"label":"Activity","id":"Activity"}};
    header = {"title":"TaskList","navigation":"new","buttons":{{"label":"Change Default Tasklist","type":"invoke.function","name":"view","id":"changetasklist"},{"label":"Switch TaskList🔁","type":"invoke.function","name":"view","emotion":"positive","id":"switch"}}};
    if(action == "changetasklist")
    {
        record_id = db.get("list").get(0).get("id");
    }
    tasklist_id = formValues.get("tasklist").get("value");
    values_map = Map();
    values_map.put("tasklistid",tasklist_id);
    db = zoho.cliq.updateRecord("redboothdb",record_id,values_map);
    elements = list();
    elements.add({"type":"title","text":"TaskList"});
    parameter = Map();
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
        footer = {"text":"Page 1","buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":"TaskList" + "|2|" + tasklist_id}}};
    }
    return {"type":"applet","tabs":tabList,"active_tab":"TaskList","sections":sections,"header":header,"footer":footer};
}
return response;
