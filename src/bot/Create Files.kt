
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
    inputs.add({"label":"Name","name":"name","placeholder":"","hint":"Please Enter an Name for the File","min_length":"0","max_length":"100","mandatory":true,"type":"text"});
    inputs.add({"label":"Attach File","name":"file","placeholder":"Attach your file here.","mandatory":true,"type":"file","multiple":false});
    form = {"type":"form","title":"Create File🗂️","name":"note","hint":"Upload a file to help your team stay organized.","button_label":"Create","inputs":inputs,"action":{"type":"invoke.function","name":"files"}};
    return form;
}
return Map();
