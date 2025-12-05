
form_data = form.get("values");
action = form_data.get("hidden");
info action;
header = Map();
header.put("Content-Type","application/json");
if(action.containsIgnoreCase("workspace"))
{
    response = Map();
    parameters = Map();
    org_name = form_data.get("name");
    org_description = form_data.get("description");
    parameters.put("name",org_name);
    if(org_description != null && org_description != "")
    {
        parameters.put("description",org_description);
    }
    response_url = invokeurl
    [
        url :"https://redbooth.com/api/3/organizations"
    type :POST
    parameters:parameters
    headers:header
    connection:"redbooth1"
    ];
    info response_url;
    if(response_url.get("error") != null)
    {
        api_error = response_url.get("error").get("message");
        bot = Map();
        bot.put("name","RedBooth Bot");
        bot.put("image","https://shorturl.at/S6Mtw");
        card = Map();
        card.put("theme","modern-inline");
        message = "⚠️ **Request Failed**\n" + "We couldn’t process your request.\n\n" + "**Error:** " + api_error;
        response.put("bot",bot);
        response.put("card",card);
        response.put("text",message);
    }
    else
    {
        query = Map();
        query.put("criteria","userid==" + user.get("id"));
        db = zoho.cliq.getRecords("redboothdb",query);
        record_id = db.get("list").get(0).get("id");
        account_id = db.get("list").get(0).get("accountid");
        if(db.get("list").get(0).get("organizationid") == 0)
        {
            workspace_id = response.get("id");
            values_map = Map();
            values_map.put("organizationid",response_url.get("id"));
            db = zoho.cliq.updateRecord("redboothdb",record_id,values_map);
        }
        bot = Map();
        bot.put("name","RedBooth Bot");
        bot.put("image","https://shorturl.at/S6Mtw");
        response.put("bot",bot);
        card = Map();
        card.put("theme","modern-inline");
        response.put("card",card);
        message = "Hey [" + user.get("first_name") + "](zohoid:" + user.get("id") + ") 👋\n" + "Great news! Your workspace **" + org_name + "** is now ready. 🚀\n" + "Start organizing tasks, collaborating with your team, and achieving more.";
        response.put("text",message);
    }
    return response;
}
else if(action.containsIgnoreCase("addmember"))
{
    splitList = action.toList("|");
    info splitList;
    action = splitList.get(0);
    organization_id = splitList.get(1);
    email = form_data.get("email");
    parameter = Map();
    parameter.put("organization_id",organization_id);
    parameter.put("email",email);
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/invitations"
    type :POST
    parameters:parameter
    headers:header
    connection:"redbooth1"
    ];
    info response;
    if(response.get("error") != null)
    {
        return {"text":"You reach the limit to you inivite member to the organization to upgradet the account","status":"failure","type":"banner"};
    }
    else
    {
        return {"text":"Sucessfully Send the Email","status":"success","type":"banner"};
    }
}
else if(action.containsIgnoreCase("changeworkspace"))
{
    tabList = {{"label":"WorkSpace","id":"Workspace"},{"label":"Project","id":"Project"},{"label":"TaskList","id":"TaskList"},{"label":"Files","id":"Files"},{"label":"Activity","id":"Activity"}};
    header = {"title":"Workspace","navigation":"new","buttons":{{"label":"Change Default Workspace","type":"invoke.function","name":"workspacewidget","id":"changeworkspace","emotion":"positive"},{"label":"Switch WorkSpace 🔁","type":"invoke.function","name":"workspacewidget","id":"switch"},{"label":"Add Memeber 👥","type":"invoke.function","name":"workspacewidget","emotion":"positive","id":"addmember"}}};
    workspace_id = form_data.get("dynamic_select").get("value");
    query = Map();
    query.put("criteria","userid==" + user.get("id"));
    db = zoho.cliq.getRecords("redboothdb",query);
    record_id = db.get("list").get(0).get("id");
    values_map = Map();
    values_map.put("organizationid",workspace_id);
    db = zoho.cliq.updateRecord("redboothdb",record_id,values_map);
    info db;
    parameter = Map();
    parameter.put("id",workspace_id);
    headers = Map();
    headers.put("Content-Type","application/json");
    workspace = invokeurl
    [
        url :"https://redbooth.com/api/3/organizations/" + workspace_id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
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
    created_time = workspace.get("created_at").toLong() * 1000;
    createdAt = created_time.toDate().toString("dd MMM yyyy");
    created_time = (workspace.get("updated_at") * 1000).toLong();
    updatedAt = created_time.toDate().toString("dd MMM yyyy, hh:mm a");
    totalMembers = workspace.get("used_users");
    totalProject = workspace.get("used_projects");
    if(workspace == null)
    {
        return {"type":"applet","data_type":"info","tabs":tabList,"info":{"title":"Your default Organization is not configured yet!","description":"Click here to configure.","image_url":"https://i.ibb.co/gSP05Yr/Cliq-automation.png","button":{"label":"Configure","type":"invoke.function","name":"cliqwidget","id":"configuration"}},"active_tab":"Workspace"};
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
        parameter.put("organization_id",workspaceId);
        parameter.put("per_page","25");
        parameter.put("page","1");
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
                    buttonList = {{"label":"Delete","type":"invoke.function","name":"view","emotion":"negative","id":title + "|" + userId},{"label":"View","type":"invoke.function","name":"view","id":title + "|" + userId,"emotion":"positive"}};
                    imageMap.put("buttons",buttonList);
                    data.add(imageMap);
                }
        elements1.add({"type":"cards","data":data,"style":{"view":"gallery","size":"small"}});
        sections.add({"id":"1","elements":elements});
        sections.add({"id":"2","elements":elements1});
        todos_url = "";
        parameter = Map();
        parameter.put("organization_id",workspaceId);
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
        info next_page;
        footer = {"text":"Page 1"};
        if(next_page.size() != 0)
        {
            footer = {"text":"Page 1","buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":"Workspace|2|" + workspaceId}}};
        }
        return {"type":"applet","tabs":tabList,"active_tab":"Workspace","sections":sections,"header":header,"footer":footer};
    }
}
else if(action.containsIgnoreCase("switch"))
{
    tabList = {{"label":"WorkSpace","id":"Workspace"},{"label":"Project","id":"Project"},{"label":"TaskList","id":"TaskList"},{"label":"Files","id":"Files"},{"label":"Activity","id":"Activity"}};
    header = {"title":"Workspace","navigation":"new","buttons":{{"label":"Change Default Workspace","type":"invoke.function","name":"workspacewidget","id":"changeworkspace"},{"label":"Switch WorkSpace 🔁","type":"invoke.function","name":"workspacewidget","id":"switch"},{"label":"Add Memeber 👥","type":"invoke.function","name":"workspacewidget","emotion":"positive","id":"addmember"}}};
    id = form_data.get("dynamic_select").get("value");
    parameter = Map();
    parameter.put("id",id);
    headers = Map();
    headers.put("Content-Type","application/json");
    workspace = invokeurl
    [
        url :"https://redbooth.com/api/3/organizations/" + id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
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
    if(workspace == null)
    {
        return {"type":"applet","data_type":"info","tabs":tabList,"info":{"title":"Your default Organization is not configured yet!","description":"Click here to configure.","image_url":"https://i.ibb.co/gSP05Yr/Cliq-automation.png","button":{"label":"Configure","type":"invoke.function","name":"cliqwidget","id":"configuration"}},"active_tab":"Workspace"};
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
        parameter.put("organization_id",workspaceId);
        parameter.put("per_page","25");
        parameter.put("page","1");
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
                    buttonList = {{"label":"Delete","type":"invoke.function","name":"view","emotion":"negative","id":title + "|" + userId},{"label":"View","type":"invoke.function","name":"view","id":title + "|" + userId,"emotion":"positive"}};
                    imageMap.put("buttons",buttonList);
                    data.add(imageMap);
                }
        elements1.add({"type":"cards","data":data,"style":{"view":"gallery","size":"small"}});
        sections.add({"id":"1","elements":elements});
        sections.add({"id":"2","elements":elements1});
        todos_url = "";
        parameter = Map();
        parameter.put("organization_id",workspaceId);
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
        info next_page;
        footer = {"text":"Page 1"};
        if(next_page.size() != 0)
        {
            footer = {"text":"Page 1","buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":"Workspace|2|" + id}}};
        }
        return {"type":"applet","tabs":tabList,"active_tab":"Workspace","sections":sections,"header":header,"footer":footer};
    }
}
else if(action.containsIgnoreCase("update"))
{
    splitList = action.toList("|");
    info splitList;
    action = splitList.get(0);
    id = splitList.get(1);
    name = form_data.get("name");
    description = form_data.get("description");
    if(description != null && description != "")
    {
        parameter.put("description",description);
    }
    parameter = Map();
    parameter.put("id",id);
    parameter.put("name",name);
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/organizations/" + id
    type :PUT
    parameters:parameter
    headers:header
    connection:"redbooth1"
    ];
    info response;
    tabList = {{"label":"WorkSpace","id":"Workspace"},{"label":"Project","id":"Project"},{"label":"TaskList","id":"TaskList"},{"label":"Files","id":"Files"},{"label":"Activity","id":"Activity"}};
    header = {"title":"Workspace","navigation":"new","buttons":{{"label":"Switch WorkSpace 🔁","type":"invoke.function","name":"workspacewidget","id":"switch"},{"label":"Add Memeber 👥","type":"invoke.function","name":"workspacewidget","emotion":"positive","id":"addmember"}}};
    parameter = Map();
    parameter.put("id",id);
    headers = Map();
    headers.put("Content-Type","application/json");
    workspace = invokeurl
    [
        url :"https://redbooth.com/api/3/organizations/" + id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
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
    if(workspace == null)
    {
        return {"type":"applet","data_type":"info","tabs":tabList,"info":{"title":"Your default Organization is not configured yet!","description":"Click here to configure.","image_url":"https://i.ibb.co/gSP05Yr/Cliq-automation.png","button":{"label":"Configure","type":"invoke.function","name":"cliqwidget","id":"configuration"}},"active_tab":"Workspace"};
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
        parameter.put("organization_id",workspaceId);
        parameter.put("per_page","25");
        parameter.put("page","1");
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
                    buttonList = {{"label":"Delete","type":"invoke.function","name":"view","emotion":"negative","id":title + "|" + userId},{"label":"View","type":"invoke.function","name":"view","id":title + "|" + userId,"emotion":"positive"}};
                    imageMap.put("buttons",buttonList);
                    data.add(imageMap);
                }
        elements1.add({"type":"cards","data":data,"style":{"view":"gallery","size":"small"}});
        sections.add({"id":"1","elements":elements});
        sections.add({"id":"2","elements":elements1});
        todos_url = "";
        parameter = Map();
        parameter.put("organization_id",workspaceId);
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
        info next_page;
        footer = {"text":"Page 1"};
        if(next_page.size() != 0)
        {
            footer = {"text":"Page 1","buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":"Workspace|2|" + organization_id}}};
        }
        return {"type":"applet","tabs":tabList,"active_tab":"Workspace","sections":sections,"header":header,"footer":footer};
    }
}
return Map();
