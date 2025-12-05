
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
        connection:"redbooth1"
        ];
        info response;
        // Extract account details (adjust based on actual API response)
        account_id = response.get("id");
        if(account_id == null || account_id.toString().isEmpty())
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
inputs = list();
parameter = Map();
header = Map();
header.put("Content-Type","application/json");
response = invokeurl
[
url :"https://redbooth.com/api/3/organizations"
type :GET
headers:header
connection:"redbooth1"
];
options = list();
for each  org in response
{
    option = Map();
    name = org.get("name");
    id = org.get("id");
    option.put("label",name);
    option.put("value",id);
    options.add(option);
    info options;
}
if(options.size() == 0)
{
    bot = Map();
    bot.put("name","RedBooth Bot");
    bot.put("image","https://shorturl.at/1VnOv");
    response.put("bot",bot);
    card = Map();
    card.put("theme","modern-inline");
    response.put("card",card);
    response.put("text","You don’t have any organizations in your account yet.");
}
else
{
    inputs.add({"type":"dynamic_select","label":"Organization","name":"dynamic_select","placeholder":"Choose from the list of options","multiple":false,"mandatory":true,"options":options});
    inputs.add({"label":"Enter the Project Name","type":"text","name":"projectname","placeholder":"Ex:Development","min_length":"0","max_length":"100","mandatory":true});
    inputs.add({"label":"Description","name":"description","placeholder":"Description for the project","min_length":"0","max_length":"400","mandatory":false,"type":"textarea"});
    inputs.add({"type":"toggle","name":"toggle","label":"Visibility","hint":"Choose whether this project is public or private.","value":true});
    inputs.add({"type":"hidden","name":"hidden","value":"project"});
    form = {"type":"form","title":"Create Project📊","name":"project","hint":"Create and assign a project to your workspace","button_label":"Create","action":{"name":"project","type":"invoke.function"},"inputs":inputs};
    return form;
}
return Map();
