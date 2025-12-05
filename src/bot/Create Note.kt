
query = Map();
query.put("criteria","userid==" + user.get("id"));
db = zoho.cliq.getRecords("redboothdb",query);
headers = Map();
headers.put("Content-Type","application/json");
if(db.get("status") == "SUCCESS")
{
    info "Success";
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
        if(account_id == "" || account_id.toString().isEmpty())
        {
            // No account found - prompt user
            info "fail";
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
            info "success";
            values_map = Map();
            info account_id;
            info user.get("id");
            values_map.put("userid",user.get("id"));
            values_map.put("accountid",account_id);
            db = zoho.cliq.createRecord("redboothdb",values_map);
            info db;
        }
    }
}
else
{
    // Database error
    response = Map();
    bot = Map();
    bot.put("name","Redbooth Bot");
    bot.put("image","https://i.imgur.com/your-redbooth-icon.png");
    response.put("bot",bot);
    card = Map();
    card.put("theme","modern-inline");
    response.put("card",card);
    response.put("text","⚠️ Oops! Something went wrong. 😔 Please try again later");
    return response;
}
user_id = db.get("list").get(0).get("accountid");
response = Map();
header = Map();
header.put("Content-Type","application/json");
parameter = Map();
parameter.put("user_id",user_id);
projects = invokeurl
[
url :"https://redbooth.com/api/3/projects"
type :GET
parameters:parameter
headers:header
connection:"redbooth1"
];
options = list();
for each  project in projects
{
    option = Map();
    option.put("value",project.get("id"));
    option.put("label",project.get("name"));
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
    inputs = List();
    inputs.add({"label":"Choose an Project","name":"project","placeholder":"","hint":"Please select an Project from this list","mandatory":true,"multiple":false,"type":"dynamic_select","options":options});
    inputs.add({"label":"Name","name":"name","placeholder":"","hint":"Please Enter an Name for the Note","min_length":"0","max_length":"100","mandatory":true,"type":"text"});
    inputs.add({"label":"Content","name":"content","placeholder":"","hint":"Please Enter the content for the Note","min_length":"0","max_length":"400","type":"textarea"});
    inputs.add({"label":"Private","name":"is_private","value":false,"type":"toggle"});
    form = {"type":"form","title":"Create Note📝","name":"note","hint":"Create a note to keep your project details organized.","button_label":"Create","inputs":inputs,"action":{"type":"invoke.function","name":"notes"}};
    return form;
}
return Map();
