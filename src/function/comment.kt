
try
{
    response = Map();
    bot = Map();
    bot.put("name","RedBooth Bot");
    bot.put("image","https://shorturl.at/1VnOv");
    response.put("bot",bot);
    card = Map();
    card.put("title","Comment");
    card.put("thumbnail","https://shorturl.at/1VnOv");
    card.put("theme","modern-inline");
    response.put("card",card);
    form_data = form.get("values");
    task_id = form_data.get("task").get("value");
    body = form_data.get("body");
    is_private = form_data.get("is_private");
    minutes = form_data.get("minutes");
    parameter = Map();
    parameter.put("target_id",task_id);
    parameter.put("target_type","Task");
    parameter.put("body",body);
    if(minutes != null && minutes != "")
    {
        parameter.put("minutes",minutes);
    }
    header = Map();
    header.put("Content-Type","application/json");
    response_url = invokeurl
    [
        url :"https://redbooth.com/api/3/comments"
    type :POST
    parameters:parameter
    headers:header
    connection:"redbooth1"
    ];
    info response_url;
    if(response_url.get("id") != null)
    {
        // Success: Project created
        name = response_url.get("body");
        id = response_url.get("id");
        slidesList = list();
        // Success message slide
        successSlide = Map();
        successSlide.put("type","text");
        successSlide.put("title","🎉 Comment Added Successfully!");
        successSlide.put("data","🎉 Your comment '" + name + "' has been successfully added and is now available for collaboration🚀");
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
        key = "comment|" + id;
        viewButton.put("key",key);
        buttonsList.add(viewButton);
        successSlide.put("buttons",buttonsList);
        slidesList.add(successSlide);
        response.put("slides",slidesList);
        response.put("text","✅ Successfully command Added: " + name);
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
        errorSlide.put("title","❌ Unable to Add Comment");
        errorSlide.put("data","Something went wrong:\n\n" + errorMessage + "\n\nPlease verify your information and try again.");
        slidesList.add(errorSlide);
        response.put("slides",slidesList);
        response.put("text","We encountered an issue while creating your Command");
        return response;
    }
}
catch (e)
{
    info e;
}
return Map();
