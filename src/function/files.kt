
formValues = form.get("values");
action = formValues.get("hidden");
if(action != null && action == "filechange")
{
    tabList = {{"label":"WorkSpace","id":"Workspace"},{"label":"Project","id":"Project"},{"label":"TaskList","id":"TaskList"},{"label":"Files","id":"Files"},{"label":"Activity","id":"Activity"}};
    project_id = formValues.get("project").get("value");
    tabId = "Files";
    header = {"title":"Project","navigation":"new","buttons":{{"label":"Switch Project🔁","type":"invoke.function","name":"view","emotion":"positive","id":"filechange"}}};
    elements = list();
    elements.add({"type":"title","text":"Files"});
    parameter = Map();
    parameter.put("project_id",project_id);
    parameter.put("type","file");
    parameter.put("page","1");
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
    if(files.size() == 0)
    {
        return {"type":"applet","data_type":"info","tabs":tabList,"info":{"title":"No files attached in this project.","description":"Files help you share important documents and resources with your team. Attach files to keep everything organized and accessible.","image_url":"https://shorturl.at/1VnOv","button":{"label":"Configure Default Project","type":"invoke.function","name":"view","emotion":"positive","id":"changeproject"}},"active_tab":tabId};
    }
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
    parameter.put("project_id",project_id);
    parameter.put("page","2");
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
    if(next_page.size() != 0)
    {
        footer = {"text":"Page 1","buttons":{{"label":"Next Page","emotion":"positive","type":"invoke.function","name":"nextpage","id":tabId + "|2|" + project_id}}};
    }
    return {"type":"applet","tabs":tabList,"active_tab":tabId,"sections":sections,"header":header,"footer":footer};
}
uploadedFile = formValues.get("file");
file_name = formValues.get("name");
// Validate file
if(uploadedFile == null)
{
    return {"text":"❌ No file uploaded"};
}
// Set parameter name for the file
uploadedFile.setparamname("asset");
// Get project ID
project_id = formValues.get("project").get("value");
// Get original filename or use default
if(file_name == null || file_name == "")
{
    file_name = "Untitled File";
}
// Create form fields as stringParts
projectIdField = Map();
projectIdField.put("stringPart","true");
projectIdField.put("paramName","project_id");
projectIdField.put("content",project_id);
isDirField = Map();
isDirField.put("stringPart","true");
isDirField.put("paramName","is_dir");
isDirField.put("content","false");
nameField = Map();
nameField.put("stringPart","true");
nameField.put("paramName","name");
nameField.put("content",file_name);
backendField = Map();
backendField.put("stringPart","true");
backendField.put("paramName","backend");
backendField.put("content","redbooth");
// Create files list
filesList = List();
filesList.add(projectIdField);
filesList.add(isDirField);
filesList.add(nameField);
filesList.add(backendField);
filesList.add(uploadedFile);
// Make the API call
api_response = invokeurl
[
url :"https://redbooth.com/api/3/files"
type :POST
files:filesList
connection:"redbooth1"
];
info api_response;
if(api_response.get("id") != null)
{
    file_name = api_response.get("name");
    file_id = api_response.get("id");
    file_size = api_response.get("size");
    uploaded_at = api_response.get("created_at");
    project_id = api_response.get("project_id");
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
    // Format file size
    size_mb = (file_size / 1048576.0).round(2);
    formatted_size = size_mb + " MB";
    if(size_mb < 1)
    {
        size_kb = (file_size / 1024.0).round(2);
        formatted_size = size_kb + " KB";
    }
    // Format upload time
    upload_timestamp = uploaded_at.toLong() * 1000;
    upload_date = upload_timestamp.toTime().toString("MMM dd, yyyy");
    // Build response with modern card structure
    response = Map();
    // === Card Header ===
    card = Map();
    card.put("title","📎 File Uploaded");
    card.put("theme","modern-inline");
    response.put("card",card);
    // === Slides ===
    slidesList = list();
    // --- Single Slide: Compact Info ---
    infoSlide = Map();
    infoSlide.put("type","text");
    infoSlide.put("title","✨ " + file_name);
    infoContent = "**Project:** " + projectName + "\n" + "**Size:** " + formatted_size + "\n" + "**Uploaded:** " + upload_date;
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
    viewButton.put("key","file|" + file_id);
    buttonsList.add(viewButton);
    infoSlide.put("buttons",buttonsList);
    slidesList.add(infoSlide);
    // Add slides to response
    response.put("slides",slidesList);
    // Short main text
    response.put("text","✅ File uploaded: " + file_name);
    return response;
}
else
{
    // Error uploading file
    errorMessage = "Unable to upload file";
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
    card.put("title","❌ Upload Failed");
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
    response.put("text","❌ File upload failed");
    return response;
}
