
form_data = form.get("values");
id = form_data.get("project").get("value");
name = form_data.get("name");
content = form_data.get("content");
is_private = form_data.get("is_private");
header = Map();
parameter = Map();
header.put("Content-Type","application/json");
parameter.put("project_id",id);
parameter.put("name",name);
if(content != null)
{
    parameter.put("content",content);
}
parameter.put("is_private",is_private);
api_response = invokeurl
[
url :"https://redbooth.com/api/3/notes"
type :POST
parameters:parameter
headers:header
connection:"redbooth1"
];
info api_response;
if(api_response.size() != 0 && api_response.get("id") > 0)
{
    note_name = api_response.get("name");
    note_id = api_response.get("id");
    note_content = ifnull(api_response.get("content"),"");
    project_id = api_response.get("project_id");
    created_at = api_response.get("created_at");
    updated_at = api_response.get("updated_at");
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
    // Format dates
    created_timestamp = created_at.toLong() * 1000;
    created_date = created_timestamp.toTime().toString("MMM dd, yyyy");
    // Build response with modern card structure
    response = Map();
    // === Card Header ===
    card = Map();
    card.put("title","📝 Note Created");
    card.put("theme","modern-inline");
    response.put("card",card);
    // === Slides ===
    slidesList = list();
    // --- Single Slide: Compact Info ---
    infoSlide = Map();
    infoSlide.put("type","text");
    if(note_name.length() > 90)
    {
        note_name = note_name.subString(0,85) + "..";
    }
    infoSlide.put("title","✨ Title:" + note_name);
    infoContent = "**Project:** " + projectName + "\n" + "**Created:** " + created_date;
    infoSlide.put("data",infoContent);
    // Always add View More button for full details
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
    viewButton.put("key","notes|" + note_id);
    buttonsList.add(viewButton);
    infoSlide.put("buttons",buttonsList);
    slidesList.add(infoSlide);
    // Add slides to response
    response.put("slides",slidesList);
    // Short main text
    response.put("text","✅ Note created: " + note_name);
    return response;
}
else
{
    // Error: Note creation failed
    errorMessage = "Unable to create note";
    if(api_response.containKey("error"))
    {
        errorDetail = api_response.get("error");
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
    response.put("text","❌ Note creation failed");
    return response;
}
