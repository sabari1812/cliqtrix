
query = Map();
query.put("criteria","userid=" + user.get("id"));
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
        connection:"redbooth1"
        ];
        info response;
        // Extract account details (adjust based on actual API response)
        account_id = response.get("id");
        account_name = response.get("name");
        if(account_id == "" || account_name == "")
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
try
{
    user_id = db.get("list").get(0).get("accountid");
    response = Map();
    id = selections.toMap().get("title");
    if(id == "Create TaskList")
    {
        parameter = Map();
        header = Map();
        parameter.put("user_id",user_id);
        projects = invokeurl
        [
            url :"https://redbooth.com/api/3/projects"
        type :GET
        parameters:parameter
        headers:header
        connection:"redbooth1"
        ];
        info projects;
        options = list();
        for each  project in projects
                {
                    option = Map();
                    id = project.get("id");
                    name = project.get("name");
                    option.put("label",name);
                    option.put("value",id);
                    options.add(option);
                }
        if(options.size() == 0)
        {
            response = Map();
            bot = Map();
            bot.put("name","Redbooth Bot");
            bot.put("image","https://i.imgur.com/your-redbooth-icon.png");
            response.put("bot",bot);
            card = Map();
            card.put("theme","modern-inline");
            response.put("card",card);
            response.put("text","⚠️ No Project found in your account. Please create a project to continue.");
            return response;
        }
        else
        {
            inputs = list();
            inputs.add({"name":"project","label":"Project Name","trigger_on_change":true,"placeholder":"Choose a project from the available options.","multiple":false,"mandatory":true,"type":"dynamic_select","options":options});
            inputs.add({"type":"hidden","name":"hidden","value":"tasklist"});
            form = {"type":"form","title":"Create TaskList📝","hint":"Create a task list to keep your project organized.","name":"form","button_label":"Create","actions":{"submit":{"type":"invoke.function","name":"tasklist"}},"inputs":inputs};
            return form;
        }
    }
    else if(id == "Create Task")
    {
        //get the db value of organizations
        parameters = Map();
        parameters.put("user_id",user_id);
        headers = Map();
        headers.put("Content-Type","application/json");
        tasklists = invokeurl
        [
            url :"https://redbooth.com/api/3/task_lists"
        type :GET
        parameters:parameters
        headers:headers
        connection:"redbooth1"
        ];
        options = list();
        for each  tasklist in tasklists
                {
                    option = Map();
                    name = tasklist.get("name");
                    tasklist_id = tasklist.get("id");
                    project_id = tasklist.get("project_id");
                    data = tasklist_id + "-" + project_id;
                    option.put("label",name);
                    option.put("value",data);
                    options.add(option);
                }
        if(options.size() == 0)
        {
            response = Map();
            bot = Map();
            bot.put("name","Redbooth Bot");
            bot.put("image","https://i.imgur.com/your-redbooth-icon.png");
            response.put("bot",bot);
            card = Map();
            card.put("theme","modern-inline");
            response.put("card",card);
            response.put("text","📝 There are no task lists associated with this user at the moment.");
            return response;
        }
        else
        {
            inputs = list();
            inputs.add({"label":"Choose an Tasklist","name":"project","trigger_on_change":true,"placeholder":"Choose a project from the available options.","multiple":false,"mandatory":true,"type":"dynamic_select","options":options});
            form = {"type":"form","title":"Create Task📋","hint":"Create a task to plan and manage your workload.","name":"form","button_label":"Create","actions":{"submit":{"type":"invoke.function","name":"task"}},"inputs":inputs};
            return form;
        }
    }
    else if(id == "MyTasks")
    {
        parameter = Map();
        header = Map();
        header.put("Content-Type","application/json");
        parameter.put("assigned_user_id",user_id);
        //acc
        tasks = invokeurl
        [
            url :"https://redbooth.com/api/3/tasks"
        type :GET
        parameters:parameter
        headers:header
        connection:"redbooth1"
        ];
        info tasks;
        response = Map();
        bot = Map();
        bot.put("name","Redbooth");
        bot.put("image","");
        response.put("bot",bot);
        card = Map();
        card.put("title","Your Assigned Tasks");
        card.put("theme","modern-inline");
        response.put("card",card);
        slidesList = list();
        if(tasks.size() == 0)
        {
            response.put("text","You don’t have any tasks assigned at the moment.”");
            return response;
        }
        // Loop through ALL tasks to build the slidesList
        for each  task in tasks
                {
                    name = task.get("name");
                    id = task.get("id");
                    status = task.get("status");
                    // Handle Name Truncation
                    if(name.length() > 48)
                    {
                        name = name.subString(0,48) + "...";
                    }
                    // --- Description Handling FIX ---
                    task_description = task.get("description");
                    display_description = "No description available.";
                    if(task_description != null && task_description != "")
                    {
                        if(task_description.length() > 47)
                        {
                            // Truncate the actual description
                            display_description = task_description.subString(0,47) + "...";
                        }
                        else
                        {
                            display_description = task_description;
                        }
                    }
                    // --- 1. Task Name Slide (slidesList0) ---
                    slidesList0 = Map();
                    slidesList0.put("type","text");
                    slidesList0.put("title",name);
                    // Used name as title, removing "Title :" prefix
                    slidesList0.put("data",display_description);
                    slidesList.add(slidesList0);
                    // --- 2. Details and Button Slide (slidesList1) ---
                    slidesList1 = Map();
                    slidesList1.put("type","label");
                    dataList = List();
                    // Add Status
                    dataList3 = Map();
                    dataList3.put("Status",status);
                    dataList.add(dataList3);
                    // Add Visibility
                    dataList4 = Map();
                    visibility_status = "";
                    if(task.get("is_private") == true)
                    {
                        // Explicitly check if it's true
                        visibility_status = "🔒 Private";
                        // Lock emoji for private
                    }
                    else
                    {
                        visibility_status = "🌐 Public";
                        // Globe emoji for public
                    }
                    dataList4.put("Visibility",visibility_status);
                    dataList.add(dataList4);
                    // **FIX IS HERE** Assign the dataList to the 'data' key of the slide Map
                    slidesList1.put("data",dataList);
                    // Add Button
                    buttonList = list();
                    buttonList0 = Map();
                    buttonList0.put("label","View Task");
                    buttonList0.put("type","+");
                    action = Map();
                    action.put("type","invoke.function");
                    data = Map();
                    data.put("name","ViewContent");
                    action.put("data",data);
                    buttonList0.put("action",action);
                    buttonList0.put("key","task|" + id);
                    buttonList.add(buttonList0);
                    slidesList1.put("buttons",buttonList);
                    slidesList.add(slidesList1);
                }
        response.put("slides",slidesList);
        response.put("text","Here are your assigned tasks. 📝");
        return response;
    }
    else if(id == "Create Comment")
    {
        parameter = Map();
        parameter.put("user_id",user_id);
        header = Map();
        header.put("Content-Type","application/json");
        tasklists = invokeurl
        [
            url :"https://redbooth.com/api/3/task_lists"
        type :GET
        parameters:parameter
        headers:header
        connection:"redbooth1"
        ];
        options = list();
        for each  tasklist in tasklists
                {
                    option = Map();
                    option.put("label",tasklist.get("name"));
                    option.put("value",tasklist.get("id"));
                    options.add(option);
                }
        if(options.size() == 0)
        {
            response = Map();
            bot = Map();
            bot.put("name","Redbooth");
            bot.put("image","");
            response.put("bot",bot);
            card = Map();
            card.put("title","Your Assigned Tasks");
            card.put("theme","modern-inline");
            response.put("card",card);
            response.put("text","💬 You don’t have any task lists to add a comment to");
            return response;
        }
        inputs = list();
        inputs.add({"label":"Tasklist","name":"tasklist","trigger_on_change":true,"placeholder":"Choose an Tasklist from the list of options","mandatory":true,"type":"dynamic_select","options":options});
        form = {"type":"form","title":"Create Comment💬","hint":"Add a comment to share your thoughts or updates.","name":"form","button_label":"Create","actions":{"submit":{"type":"invoke.function","name":"comment"}},"inputs":inputs};
        return form;
    }
}
catch (e)
{
    response = Map();
    bot = Map();
    bot.put("name","Redbooth");
    bot.put("image","");
    response.put("bot",bot);
    card = Map();
    card.put("title","Your Assigned Tasks");
    card.put("theme","modern-inline");
    response.put("card",card);
    response.put("text","Please pick an option from the available selections. 😔");
    return response;
}
return response;
