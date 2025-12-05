
arg = target.get("id");
info arg;
header = Map();
header.put("Content-Type","application/json");
query_map = Map();
criteria_string = "userid==" + user.get("id");
query_map.put("criteria",criteria_string);
response_map = zoho.cliq.getRecords("redboothdb",query_map);
organizationId_db = 0;
if(response_map.get("status").containsIgnoreCase("success") && response_map.get("list").size() > 0)
{
    organizationId_db = response_map.get("list").get(0).get("organizationid");
}
if(arg.containsIgnoreCase("addmember"))
{
    action = target.get("id");
    splitList = action.toList("|");
    info splitList;
    action = splitList.get(0);
    id = splitList.get(1);
    inputs = List();
    inputs.add({"label":"Email","name":"email","placeholder":"Please Enter the Email","mandatory":false,"type":"text","format":"email"});
    inputs.add({"type":"hidden","name":"hidden","value":"addmember|" + id});
    form = {"type":"form","title":"Add Member👥","name":"workspace","hint":"Invite members to your organization using their email address","button_label":"Submit","inputs":inputs,"action":{"type":"invoke.function","name":"workspace"}};
    return form;
}
else if(arg.containsIgnoreCase("changeworkspace"))
{
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/organizations"
    type :GET
    headers:header
    connection:"redbooth1"
    ];
    options = List();
    for each  workspace in response
            {
                option = Map();
                id = workspace.get("id");
                if(organizationId_db == id)
                {
                    continue;
                }
                name = workspace.get("name");
                option.put("value",id);
                option.put("label",name);
                options.add(option);
            }
    inputs = list();
    inputs.add({"label":"Workspace","name":"dynamic_select","placeholder":"Choose a workspace from the list","multiple":false,"mandatory":false,"type":"dynamic_select","options":options});
    inputs.add({"type":"hidden","name":"hidden","value":"changeworkspace"});
    form = {"type":"form","title":"Change Default Workspace","name":"switchworkspace","hint":"Select a workspace to set as your default in Zoho Cliq.","button_label":"Submit","inputs":inputs,"action":{"type":"invoke.function","name":"workspace"}};
    return form;
}
else if(arg.containsIgnoreCase("switch"))
{
    workspaces = invokeurl
    [
        url :"https://redbooth.com/api/3/organizations"
    type :GET
    headers:header
    connection:"redbooth1"
    ];
    info workspaces;
    options = list();
    for each  workspace in workspaces
            {
                option = Map();
                id = workspace.get("id");
                if(organizationId_db == id)
                {
                    continue;
                }
                name = workspace.get("name");
                option.put("value",id);
                option.put("label",name);
                options.add(option);
            }
    inputs = list();
    inputs.add({"label":"Switch Workspace","name":"dynamic_select","placeholder":"Choose a workspace from the list","multiple":false,"mandatory":false,"type":"dynamic_select","options":options});
    inputs.add({"type":"hidden","name":"hidden","value":"switch"});
    form = {"type":"form","title":"Switch Workspace","name":"switchworkspace","hint":"Select a workspace to switch within Zoho Cliq","button_label":"Submit","inputs":inputs,"action":{"type":"invoke.function","name":"workspace"}};
    return form;
}
else if(arg.containsIgnoreCase("edit"))
{
    action = target.get("id");
    splitList = action.toList("|");
    info splitList;
    action = splitList.get(0);
    id = splitList.get(1);
    parameter = Map();
    parameter.put("id",id);
    headers = Map();
    headers.put("Content-Type","application/json");
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/organizations/" + id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    info response;
    inputs = list();
    name = response.get("name");
    description = "";
    if(response.get("description") != null)
    {
        description = response.get("description");
    }
    inputs.add({"label":"Workspace Name","name":"name","placeholder":"Enter the workspace name","mandatory":true,"type":"text","min_length":"1","max_length":"50","value":name});
    inputs.add({"label":"Description","name":"description","placeholder":"Enter a short description (optional)","mandatory":false,"type":"textarea","min_length":"0","max_length":"500","value":description});
    inputs.add({"type":"hidden","name":"hidden","value":"update|" + id});
    form = {"type":"form","title":"Update the Workspace","name":"workspace","hint":"Modify the workspace details and submit your changes","button_label":"Submit","inputs":inputs,"action":{"type":"invoke.function","name":"workspace"}};
    return form;
}
else if(arg.containsIgnoreCase("delete"))
{
    splitList = arg.toList("|");
    info splitList;
    action = splitList.get(0);
    id = splitList.get(1);
    parameter = Map();
    parameter.put("user_id",id);
    header = Map();
    header.put("Content-Type","application/json");
    member = invokeurl
    [
        url :"https://redbooth.com/api/3/memberships/" + id
    type :GET
    parameters:parameter
    headers:header
    connection:"redbooth1"
    ];
    member_id = member.get("id");
    parameter = Map();
    parameter.put("id",member_id);
    response = invokeurl
    [
        url :"https://redbooth.com/api/3/memberships/" + member_id
    type :DELETE
    parameters:parameter
    headers:header
    connection:"redbooth1"
    ];
    info response;
    if(response.get("error") != null)
    {
    }
    else
    {
        tabList = {{"label":"WorkSpace","id":"Workspace"},{"label":"Project","id":"Project"},{"label":"TaskList","id":"TaskList"},{"label":"Files","id":"Files"},{"label":"Activity","id":"Activity"}};
        header = {"title":"🏠 Home","navigation":"new","buttons":{{"label":"Change Default WorkSpace 👀","type":"invoke.function","name":"workspacewidget","emotion":"positive","id":"changeworkspace"},{"label":"Switch WorkSpace 🔁","type":"invoke.function","name":"workspacewidget","id":"switchworkspace"},{"label":"Add Memeber 👥","type":"invoke.function","name":"workspacewidget","emotion":"positive","id":"addmember"}}};
        headers = Map();
        headers.put("Content-Type","application/json");
        workspaces = invokeurl
        [
            url :"https://redbooth.com/api/3/organizations"
        type :GET
        headers:headers
        connection:"redbooth1"
        ];
        for each  workspace in workspaces
                {
                    id = workspace.get("id");
                    title = workspace.get("name");
                    description = "-";
                    if(workspace.get("description") != null)
                    {
                        description = workspace.get("description");
                    }
                    timestamp = workspace.get("created_at");
                    dateTime = timestamp * 1000;
                    convertedDate = dateTime.toDateTime();
                    createdAt = convertedDate.toString("yyyy-MM-dd");
                    timestamp = workspace.get("updated_at");
                    dateTime = timestamp * 1000;
                    convertedDate = dateTime.toDateTime();
                    updatedAt = convertedDate.toString("yyyy-MM-dd");
                    totalMembers = workspace.get("available_users");
                    totalProject = workspace.get("available_projects");
                    break;
                }
        elements = list();
        sections = list();
        elements.add({"type":"fields","data":{{"Title":title},{"Description":description},{"Total Members":totalMembers},{"Total Projects":totalProject},{"Created At":createdAt},{"Updated At":updatedAt}}});
        elements.add({"type":"buttons","buttons":{{"label":"Delete","type":"invoke.function","name":"sample","id":"1","emotion":"negative"},{"label":"Edit","type":"invoke.function","name":"workspacewidget","emotion":"positive","id":"delete"}}});
        elements.add({"type":"divider"});
        elements1 = list();
        elements1.add({"type":"title","text":"People's"});
        users = invokeurl
        [
            url :"https://redbooth.com/api/3/users"
        type :GET
        headers:headers
        connection:"redbooth1"
        ];
        data = list();
        for each  user in users
                {
                    imageMap = Map();
                    id = user.get("id");
                    first_name = user.get("first_name");
                    last_name = user.get("last_name");
                    imageMap.put("title",first_name + " " + last_name);
                    imageMap.put("image_url",user.get("profile_avatar_url"));
                    buttonList = {{"label":"Delete","type":"invoke.function","name":"workspacewidget","emotion":"negative","id":"delete|" + id},{"label":"View","type":"invoke.function","name":"workspacewidget","id":"view|" + id,"emotion":"positive"}};
                    imageMap.put("buttons",buttonList);
                    data.add(imageMap);
                }
        elements1.add({"type":"cards","data":data,"style":{"view":"gallery","size":"small"}});
        sections.add({"id":"1","elements":elements});
        sections.add({"id":"2","elements":elements1});
        return {"type":"applet","tabs":tabList,"active_tab":id,"sections":sections,"header":header};
    }
}
return Map();
