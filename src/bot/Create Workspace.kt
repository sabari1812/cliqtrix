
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
inputs = List();
inputs.add({"label":"WorkSpace","name":"name","placeholder":"Zylker Solution","hint":"Please Enter the WorkSpace Name","min_length":"0","max_length":"100","mandatory":true,"type":"text"});
inputs.add({"label":"Description","name":"description","placeholder":"Workspace purpose and overview","hint":"Please Enter the overview of the Workspace","min_length":"0","max_length":"400","mandatory":false,"type":"textarea"});
inputs.add({"name":"hidden","type":"hidden","value":"workspace"});
form = {"type":"form","title":"Create WorkSpace🏢","name":"addworkspaceform","hint":"Create a WorkSpace to help you stay organized with our team","button_label":"Create","inputs":inputs,"action":{"type":"invoke.function","name":"workspace"}};
return form;
