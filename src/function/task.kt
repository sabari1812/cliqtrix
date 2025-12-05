
form_data = form.get("values");
action = form_data.get("hidden");
if(action != null && action == "activity")
{
    tabList = {{"label":"WorkSpace","id":"Workspace"},{"label":"Project","id":"Project"},{"label":"TaskList","id":"TaskList"},{"label":"Files","id":"Files"},{"label":"Activity","id":"Activity"}};
    sections = list();
    header = {"title":"Project Activities","navigation":"new","buttons":{{"label":"Choose Options","type":"invoke.function","name":"activitywidget","emotion":"positive","id":"refreshActivity"}}};
    organization_id = form_data.get("organization").get("value");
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
                assigned_id = ifnull(activity_map.get("assigned_id"),"-");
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
                elements.add({"type":"title","text":"📌 " + title});
                elements.add({"type":"fields","data":{{"Target Type":target_type},{"Action":action},{"Created At":created_time},{"Body":body},{"Due on":due_on},{"Assigned":assigned_id}},"style":{"short":true}});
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
        footer = {"text":"Page 1","buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":"Activity" + "|2|" + organization_id}}};
    }
    return {"type":"applet","tabs":tabList,"active_tab":"Activity","sections":sections,"header":header,"footer":footer};
}
element = form_data.get("project").get("value").toList("-");
tasklist_id = element.get(0);
project_id = element.get(1);
name = form_data.get("name");
description = form_data.get("description");
due_on = form_data.get("due_on");
start_on = form_data.get("start_on");
is_private = form_data.get("is_private");
status = form_data.get("status");
assigned_id = form_data.get("assigned_id").get("value");
parameter = Map();
parameter.put("task_list_id",tasklist_id);
parameter.put("project_id",project_id);
parameter.put("name",name);
//parameter.put("project_id",project_id);
if(description != null && description != "")
{
    parameter.put("description",description);
}
// if(is_private!=null){
// 	parameter.put("is_private",is_private);
// }
if(due_on != null && due_on != "")
{
    parameter.put("due_on",due_on);
}
// if(status!=null){
// 	parameter.put("status",status);
// }
if(start_on != null && start_on != "")
{
    parameter.put("start_on",start_on);
}
if(assigned_id != null && assigned_id != "")
{
    parameter.put("assigned_user_ids",assigned_id);
}
response = Map();
header = Map();
header.put("Content-Type","application/json");
try
{
    response_url = invokeurl
    [
        url :"https://redbooth.com/api/3/tasks"
    type :POST
    parameters:parameter
    headers:header
    connection:"redbooth1"
    ];
    info "Success Response: " + response_url;
    if(response_url.get("id") != null)
    {
        // Success: Project created
        name = response_url.get("name");
        id = response_url.get("id");
        slidesList = list();
        // Success message slide
        successSlide = Map();
        successSlide.put("type","text");
        successSlide.put("title","🎉 Task Created Successfully!");
        successSlide.put("data","Your Task '" + name + "' has been created and is ready for collaboration.\n🚀 Ready to start tracking progress");
        // Add action buttons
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
        viewButton.put("key","task|" + id);
        buttonsList.add(viewButton);
        successSlide.put("buttons",buttonsList);
        slidesList.add(successSlide);
        response.put("slides",slidesList);
        response.put("text","✅ Successfully created Task: " + name);
        return response;
    }
    else
    {
        // Error: Project creation failed
        errorMessage = response_url.get("error").get("message");
        slidesList = list();
        // Error message slide
        errorSlide = Map();
        errorSlide.put("type","text");
        errorSlide.put("title","❌ Unable to Create Task");
        errorSlide.put("data","Something went wrong. Please verify your information and try again.");
        slidesList.add(errorSlide);
        response.put("slides",slidesList);
        response.put("text","We encountered an issue while creating your Task");
        return response;
    }
}
catch (e)
{
    info "Error occurred: " + e;
    // This will show you the actual error details
}
return Map();
