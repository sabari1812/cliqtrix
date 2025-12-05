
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
action = target.get("id");
info action;
splitList = action.toList("|");
info splitList;
tabId = splitList.get(0);
page = splitList.get(1);
url_id = splitList.get(2);
per_page = 25;
headers = Map();
headers.put("Content-Type","application/json");
tabList = {{"label":"WorkSpace","id":"Workspace"},{"label":"Project","id":"Project"},{"label":"TaskList","id":"TaskList"},{"label":"Files","id":"Files"},{"label":"Activity","id":"Activity"}};
if(tabId == "Workspace" && page == 1)
{
    header = {"title":"Workspace","navigation":"continue","buttons":{{"label":"Switch WorkSpace 🔁","type":"invoke.function","name":"workspacewidget","id":"switch"},{"label":"Add Memeber 👥","type":"invoke.function","name":"workspacewidget","emotion":"positive","id":"addmember"}}};
    query_map = Map();
    criteria_string = "userid==" + user.get("id");
    query_map.put("criteria",criteria_string);
    response_db = zoho.cliq.getRecords("redboothdb",query_map);
    parameter = Map();
    parameter.put("id",url_id);
    workspace = invokeurl
    [
        url :"https://redbooth.com/api/3/organizations/" + url_id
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
    // 			if(workspace.get("description") != null)
    // 			{
    // 				description = workspace.get("description");
    // 			}
    timestamp = workspace.get("created_at");
    dateTime = timestamp * 1000;
    convertedDate = dateTime.toDateTime();
    createdAt = convertedDate.toString("yyyy-MM-dd");
    timestamp = workspace.get("updated_at");
    dateTime = timestamp * 1000;
    convertedDate = dateTime.toDateTime();
    updatedAt = convertedDate.toString("yyyy-MM-dd");
    totalMembers = workspace.get("used_users");
    totalProject = workspace.get("used_projects");
    if(workspace == null)
    {
        return {"type":"applet","data_type":"info","tabs":tabList,"info":{"title":"Your default Organization is not configured yet!","description":"Click here to configure.","image_url":"https://i.ibb.co/gSP05Yr/Cliq-automation.png","button":{"label":"Configure","type":"invoke.function","name":"cliqwidget","id":"configuration"}},"active_tab":tabId};
    }
    else
    {
        elements = list();
        sections = list();
        elements.add({"type":"fields","data":{{"Title":title},{"Description":description},{"Total Members":totalMembers},{"Total Projects":totalProject},{"Created At":createdAt},{"Updated At":updatedAt}}});
        elements.add({"type":"buttons","buttons":{{"label":"Delete","type":"invoke.function","name":"workspacewidget","id":"1","emotion":"negative"},{"label":"Edit","type":"invoke.function","name":"workspacewidget","emotion":"positive","id":"edit|" + workspaceId}}});
        elements.add({"type":"divider"});
        elements1 = list();
        elements1.add({"type":"title","text":"People's"});
        parameter = Map();
        parameter.put("organization_id",url_id);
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
        hasMore = false;
        if(users.size() > 25)
        {
            hasMore = true;
        }
        for each  people in users
                {
                    imageMap = Map();
                    userId = people.get("id");
                    first_name = people.get("first_name");
                    last_name = people.get("last_name");
                    imageMap.put("title",first_name + " " + last_name);
                    imageMap.put("image_url",people.get("profile_avatar_url"));
                    buttonList = {{"label":"Delete","type":"invoke.function","name":"view","emotion":"negative","id":title + "|" + userId},{"label":"View","type":"invoke.function","name":"view","id":title + "|" + userId,"emotion":"positive"}};
                    imageMap.put("buttons",buttonList);
                    data.add(imageMap);
                }
        elements1.add({"type":"cards","data":data,"style":{"view":"gallery","size":"small"}});
        sections.add({"id":"1","elements":elements});
        sections.add({"id":"2","elements":elements1});
        todos_url = "";
        parameter = Map();
        parameter.put("organization_id",url_id);
        parameter.put("per_page","25");
        parameter.put("page",(page.toNumber() + 1).toString());
        next_page = invokeurl
        [
            url :"https://redbooth.com/api/3/users"
        type :GET
        parameters:parameter
        headers:headers
        connection:"redbooth1"
        ];
        if(page.toNumber() <= 1 && next_page.size() != 0)
        {
            footer = {"text":"Page " + page,"buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
        }
        else if(page.toNumber() > 1 && next_page.size() != 0)
        {
            footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id},{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
        }
        else if(next_page.size() == 0)
        {
            footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id}}};
        }
        return {"type":"applet","tabs":tabList,"active_tab":"Workspace","sections":sections,"header":header,"footer":footer};
    }
}
else if(tabId == "Files")
{
    header = {"title":"TaskList","navigation":"new","buttons":{{"label":"Switch TaskList🔁","type":"invoke.function","name":"project","emotion":"positive","id":"createproject"},{"label":"Delete","type":"invoke.function","name":"projectwidget","emotion":"negative","id":"configure"}}};
    header = {"title":"Project","navigation":"new","buttons":{{"label":"Switch Project🔁","type":"invoke.function","name":"project","emotion":"positive","id":"createproject"}}};
    elements = list();
    elements.add({"type":"title","text":"Files"});
    parameter = Map();
    parameter.put("project_id",url_id);
    parameter.put("type","file");
    parameter.put("page",page);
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
    parameter.put("project_id",url_id);
    parameter.put("page",(page.toNumber() + 1).toString());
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
    if(page.toNumber() <= 1 && next_page.size() != 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
    }
    else if(page.toNumber() > 1 && next_page.size() != 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id},{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
    }
    else if(next_page.size() == 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id}}};
    }
    return {"type":"applet","tabs":tabList,"active_tab":tabId,"sections":sections,"header":header,"footer":footer};
}
else if(tabId == "TaskList" && page.toNumber() == 1)
{
    header = {"title":"TaskList","navigation":"new","buttons":{{"label":"Switch TaskList🔁","type":"invoke.function","name":"project","emotion":"positive","id":"createproject"},{"label":"Delete","type":"invoke.function","name":"projectwidget","emotion":"negative","id":"configure"}}};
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
    if(tasklist.get("start_on") != null)
    {
        start_on = tasklist.get("start_on");
    }
    finish_on = "-";
    if(tasklist.get("finish_on") != null)
    {
        finish_on = tasklist.get("finish_on");
    }
    completed_at = "-";
    if(tasklist.get("completed_at") != null)
    {
        completed_at = tasklist.get("completed_at");
    }
    status = "🟢 Active";
    if(tasklist.get("archived") == true)
    {
        status = "🔴 Not Active";
    }
    complete_task = tasklist.get("tasks_count");
    incomplete_task = tasklist.get("archived_tasks_count");
    timestamp = tasklist.get("created_at");
    dateTime = timestamp * 1000;
    convertedDate = dateTime.toDateTime();
    created_at = convertedDate.toString("yyyy-MM-dd");
    timestamp = tasklist.get("updated_at");
    dateTime = timestamp * 1000;
    convertedDate = dateTime.toDateTime();
    updated_at = convertedDate.toString("yyyy-MM-dd");
    elements.add({"type":"fields","data":{{"Name":name},{"Description":description},{"Status":status},{"Completed Task":complete_task},{"Incomplete Task":incomplete_task},{"Start Date":start_on},{"End Date":finish_on},{"Completed At":completed_at},{"Created At":created_at},{"Updated At":updated_at}}});
    sections = list();
    sections.add({"id":"4","elements":elements});
    elements1 = list();
    elements1.add({"type":"title","text":"Tasks"});
    parameter = Map();
    parameter.put("task_list_id",url_id);
    parameter.put("archived","true,false");
    parameter.put("page",page);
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
                buttonList = {{"label":"Delete","type":"invoke.function","name":"buttonfunction","id":"delete|" + id,"emotion":"negative"},{"label":"View","type":"invoke.function","name":"view","id":name + "|" + id,"emotion":"positive"}};
                eachData.put("buttons",buttonList);
                dataList.add(eachData);
            }
    elements1.add({"type":"cards","data":dataList,"style":{"view":"gallery","size":"small"}});
    sections.add({"id":"5","elements":elements1});
    parameter = Map();
    parameter.put("task_list_id",url_id);
    parameter.put("per_page","25");
    parameter.put("page",(page.toNumber() + 1).toString());
    next_page = invokeurl
    [
        url :"https://redbooth.com/api/3/tasks"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    footer = {"text":"Page 1"};
    if(page.toNumber() <= 1 && next_page.size() != 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
    }
    else if(page.toNumber() > 1 && next_page.size() != 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id},{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
    }
    else if(next_page.size() == 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id}}};
    }
    return {"type":"applet","tabs":tabList,"active_tab":tabId,"sections":sections,"header":header,"footer":footer};
}
else if(tabId == "TaskList")
{
    header = {"title":"Page " + page,"navigation":"continue"};
    elements = list();
    elements.add({"type":"title","text":"Tasks"});
    parameter = Map();
    parameter.put("task_list_id",url_id);
    parameter.put("archived","true,false");
    parameter.put("per_page","25");
    parameter.put("page",page);
    tasks = invokeurl
    [
        url :"https://redbooth.com/api/3/tasks"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info tasks;
    if(tasks.size() == 0)
    {
        info "no";
    }
    dataList = list();
    for each  task in tasks
            {
                eachData = Map();
                id = task.get("id");
                name = task.get("name");
                eachData.put("title",name);
                eachData.put("image_url","https://image2url.com/images/1763821421190-c8f2a4d7-1f57-40c6-8822-1ffec3a37f2e.png");
                buttonList = {{"label":"Delete","type":"invoke.function","name":"buttonfunction","id":"delete|" + id,"emotion":"negative"},{"label":"View","type":"invoke.function","name":"view","id":name + "|" + id,"emotion":"positive"}};
                eachData.put("buttons",buttonList);
                dataList.add(eachData);
            }
    sections = list();
    elements.add({"type":"cards","data":dataList,"style":{"view":"gallery","size":"small"}});
    sections.add({"id":"5","elements":elements});
    parameter = Map();
    parameter.put("task_list_id",url_id);
    parameter.put("per_page","25");
    parameter.put("page",(page.toNumber() + 1).toString());
    next_page = invokeurl
    [
        url :"https://redbooth.com/api/3/tasks"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    footer = {"text":"Page 1"};
    if(page.toNumber() <= 1 && next_page.size() != 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
    }
    else if(page.toNumber() > 1 && next_page.size() != 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id},{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
    }
    else if(next_page.size() == 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id}}};
    }
    return {"type":"applet","tabs":tabList,"active_tab":tabId,"sections":sections,"header":header,"footer":footer};
}
//if the page is greater than 1 show like this
else if(tabId == "Workspace")
{
    sections = List();
    elements = List();
    header = {"title":"Page " + page,"navigation":"continue"};
    parameter = Map();
    parameter.put("organization_id",url_id);
    users = invokeurl
    [
        url :"https://redbooth.com/api/3/organizations/" + url_id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    title = "";
    data = list();
    for each  people in users
            {
                imageMap = Map();
                userId = people.get("id");
                first_name = people.get("first_name");
                last_name = people.get("last_name");
                imageMap.put("title",first_name + " " + last_name);
                imageMap.put("image_url",people.get("profile_avatar_url"));
                buttonList = {{"label":"Delete","type":"invoke.function","name":"view","emotion":"negative","id":title + "|" + userId},{"label":"View","type":"invoke.function","name":"view","id":title + "|" + userId,"emotion":"positive"}};
                imageMap.put("buttons",buttonList);
                data.add(imageMap);
            }
    elements1 = list();
    elements1.add({"type":"cards","data":data,"style":{"view":"gallery","size":"small"}});
    sections.add({"id":"1","elements":elements});
    sections.add({"id":"2","elements":elements1});
    parameter = Map();
    parameter.put("organization_id",url_id);
    parameter.put("per_page","25");
    parameter.put("page",(page.toNumber() + 1).toString());
    next_page = invokeurl
    [
        url :"https://redbooth.com/api/3/users"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    if(page.toNumber() <= 1 && next_page.size() != 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
    }
    else if(page.toNumber() > 1 && next_page.size() != 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id},{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
    }
    else if(next_page.size() == 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id}}};
    }
    return {"type":"applet","tabs":tabList,"active_tab":"Workspace","sections":sections,"header":header,"footer":footer};
}
// project first page
else if(tabId == "Project" && page == 1)
{
    sections = list();
    elements = list();
    headers = Map();
    headers.put("Content-Type","application/json");
    header = {"title":"Project","navigation":"new","buttons":{{"label":"Switch Project🔁","type":"invoke.function","name":"project","emotion":"positive","id":"createproject"},{"label":"Add Memebers 👥","type":"invoke.function","name":"projectwidget","emotion":"negative","id":"configure"}}};
    project_id = db.get("list").get(0).get("projectid");
    info project_id;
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
    projectId = project.get("id");
    projectName = project.get("name");
    timestamp = project.get("created_at");
    dateTime = timestamp * 1000;
    convertedDate = dateTime.toDateTime();
    createdAt = convertedDate.toString("yyyy-MM-dd");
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
                    completionPercentage = completedCount.toDecimal() / totalCount.toDecimal() * 100;
                    data.add({"label":taskListName,"value":completionPercentage.round(0)});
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
    elements3 = list();
    elements3.add({"type":"title","text":"Note's for the Project"});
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
    data = list();
    for each  note in notes
            {
                imageMap = Map();
                id = note.get("id");
                name = note.get("name");
                imageMap.put("title",name);
                imageMap.put("image_url","https://image2url.com/images/1763821224376-e7a57894-03a1-43fe-98db-2f3759d76f8b.png");
                buttonList = {{"label":"Delete","type":"invoke.function","name":"view","id":name + "|" + id,"emotion":"negative"},{"label":"View","type":"invoke.function","name":"view","id":name + "|" + id,"emotion":"positive"}};
                imageMap.put("buttons",buttonList);
                data.add(imageMap);
            }
    parameter = Map();
    parameter.put("per_page","25");
    parameter.put("page",(page.toNumber() + 1).toString());
    parameter.put("project_id",url_id);
    next_page = invokeurl
    [
        url :"https://redbooth.com/api/3/notes"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info "size" + next_page.size();
    footer = Map();
    if(page.toNumber() <= 1 && next_page.size() != 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
    }
    else if(page.toNumber() > 1 && next_page.size() != 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id},{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
    }
    else if(next_page.size() == 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id}}};
    }
    //	footer = {"text":"Page" + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|2"}}};
    elements3.add({"type":"cards","data":data,"style":{"view":"gallery","size":"small"}});
    sections.add({"id":"4","elements":elements3});
    return {"type":"applet","tabs":tabList,"active_tab":tabId,"sections":sections,"header":header,"footer":footer};
}
//next page for the project
else if(tabId == "Project")
{
    parameter = Map();
    header = {"title":"Page " + page,"navigation":"continue"};
    elements = list();
    elements.add({"type":"title","text":"Note's for the Project"});
    info project_id;
    parameter.put("project_id",url_id);
    parameter.put("per_page","25");
    parameter.put("page",page);
    notes = invokeurl
    [
        url :"https://redbooth.com/api/3/notes"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info notes;
    data = list();
    for each  note in notes
            {
                imageMap = Map();
                id = note.get("id");
                name = note.get("name");
                imageMap.put("title",name);
                imageMap.put("image_url","https://image2url.com/images/1763821224376-e7a57894-03a1-43fe-98db-2f3759d76f8b.png");
                buttonList = {{"label":"Delete","type":"invoke.function","name":"view","id":name + "|" + id,"emotion":"negative"},{"label":"View","type":"invoke.function","name":"view","id":name + "|" + id,"emotion":"positive"}};
                imageMap.put("buttons",buttonList);
                data.add(imageMap);
            }
    elements.add({"type":"cards","data":data,"style":{"view":"gallery","size":"small"}});
    sections = list();
    sections.add({"id":"4","elements":elements});
    parameter = Map();
    parameter.put("project_id",url_id);
    parameter.put("per_page","25");
    parameter.put("page",(page.toNumber() + 1).toString());
    next_page = invokeurl
    [
        url :"https://redbooth.com/api/3/notes"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    if(page.toNumber() <= 1 && next_page.size() != 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
    }
    else if(page.toNumber() > 1 && next_page.size() != 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id},{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
    }
    else if(next_page.size() == 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id}}};
    }
    return {"type":"applet","tabs":tabList,"active_tab":tabId,"sections":sections,"header":header,"footer":footer};
}
//next page for the activity
else if(tabId == "Activity")
{
    sections = list();
    header = {"title":"Page " + page,"navigation":"continue"};
    headers = Map();
    headers.put("Content-Type","application/json");
    // 🔹 Fetch Redbooth activities
    parameter = Map();
    parameter.put("organization_id",url_id);
    parameter.put("per_page","18");
    parameter.put("page",page);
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
    info page.toNumber();
    parameter = Map();
    parameter.put("organization_id",url_id);
    parameter.put("per_page","18");
    parameter.put("page",(page.toNumber() + 1).toString());
    next_page = invokeurl
    [
        url :"https://redbooth.com/api/3/activities"
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info "next page" + next_page + next_page.size();
    footer = {"text":"Page " + page};
    if(page.toNumber() <= 1 && next_page.size() != 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
    }
    else if(page.toNumber() > 1 && next_page.size() != 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id},{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() + 1).toString() + "|" + url_id}}};
    }
    else if(next_page.size() == 0)
    {
        footer = {"text":"Page " + page,"buttons":{{"label":"Prev Page","emotion":"negative","type":"invoke.function","name":"nextpage","id":tabId + "|" + (page.toNumber() - 1).toString() + "|" + url_id}}};
    }
    return {"type":"applet","tabs":tabList,"active_tab":tabId,"sections":sections,"header":header,"footer":footer};
}
return Map();
