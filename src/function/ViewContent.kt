
active_tab = arguments.get("key");
if(active_tab == "webhook")
{
}
if(active_tab.containsIgnoreCase("task"))
{
    splitList = active_tab.toList("|");
    task_id = splitList.get(1);
    // Construct the URL using the task ID
    url_endpoint = "https://redbooth.com/api/3/tasks/" + task_id;
    parameter = Map();
    headers = Map();
    headers.put("Content-Type","application/json");
    task_data = invokeurl
    [
        url :url_endpoint
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    response = Map();
    bot = Map();
    bot.put("name","Redbooth");
    bot.put("image","https://shorturl.at/1VnOv");
    response.put("bot",bot);
    card = Map();
    card.put("title","Task Details📝");
    card.put("theme","modern-inline");
    response.put("card",card);
    slidesList = list();
    // --- 1. Text Slide for Name and Description (slidesList0) ---
    slidesList0 = Map();
    slidesList0.put("type","text");
    name = task_data.get("name");
    if(name.length() > 89)
    {
        name = name.subString(0,90) + "..";
    }
    slidesList0.put("title","Title: " + name);
    task_description = task_data.get("description");
    if(task_description != null)
    {
        slidesList0.put("data","Description: " + task_description);
    }
    else
    {
        slidesList0.put("data","Description: " + "-");
    }
    slidesList.add(slidesList0);
    // --- 2. Label Slide for Key Details (slidesList1) ---
    slidesList1 = Map();
    slidesList1.put("type","label");
    slidesList1.put("title","Task Status & Dates");
    dataList = list();
    // Key 0: Status
    statusMap = Map();
    statusMap.put("Status",task_data.get("status"));
    dataList.add(statusMap);
    // Key 1: Urgent
    urgentValue = "✖️ No";
    // Fixed potential typo: changed 'urget' to 'urgent'
    if(task_data.get("urgent") == true)
    {
        urgentValue = "✔️ Yes";
    }
    urgentMap = Map();
    urgentMap.put("Urgent",urgentValue);
    dataList.add(urgentMap);
    // Key 2: Start Date
    startMap = Map();
    startMap.put("Start Date","-");
    if(task_data.get("start_on") != null && task_data.get("start_on") != "")
    {
        startMap.put("Start Date",task_data.get("start_on"));
    }
    dataList.add(startMap);
    // Key 3: Due Date
    dueMap = Map();
    dueMap.put("End Date","-");
    if(task_data.get("due_on") != null && task_data.get("due_on") != "")
    {
        dueMap.put("Due Date",task_data.get("due_on"));
    }
    dataList.add(dueMap);
    slidesList1.put("data",dataList);
    slidesList.add(slidesList1);
    // Add the completed label slide
    // Set the slides and return the response
    response.put("slides",slidesList);
    response.put("text","Here are the details for your Redbooth task! 🚀");
    return response;
}
else if(active_tab.containsIgnoreCase("file"))
{
    splitList = active_tab.toList("|");
    file_id = splitList.get(1);
    parameter = Map();
    parameter.put("id",file_id);
    headers = Map();
    headers.put("Content-Type","application/json");
    api_response = invokeurl
    [
        url :"https://redbooth.com/api/3/files/" + file_id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    if(api_response.size() != 0 && api_response.get("id") > 0)
    {
        file_name = api_response.get("name");
        file_id = api_response.get("id");
        file_size = api_response.get("size");
        project_id = api_response.get("project_id");
        created_at = api_response.get("created_at");
        updated_at = api_response.get("updated_at");
        backend = api_response.get("backend");
        is_dir = ifnull(api_response.get("is_dir"),false);
        is_downloadable = ifnull(api_response.get("is_downloadable"),false);
        download_url = api_response.get("download_url");
        preview_url = api_response.get("preview_url");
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
        // Format dates
        created_timestamp = created_at.toLong() * 1000;
        updated_timestamp = updated_at.toLong() * 1000;
        created_date = created_timestamp.toTime().toString("MMMM dd, yyyy");
        updated_date = updated_timestamp.toTime().toString("MMM dd, yyyy • hh:mm a");
        // Determine file type
        fileType = "File";
        if(is_dir)
        {
            fileType = "Folder";
        }
        // Build response with modern card structure
        response = Map();
        // === Card Header ===
        card = Map();
        card.put("title","📎 File Details");
        card.put("theme","modern-inline");
        response.put("card",card);
        // === Slides ===
        slidesList = list();
        // --- Slide 1: File Information ---
        infoSlide = Map();
        infoSlide.put("type","text");
        infoSlide.put("title","✨ File Information");
        infoContent = "**File Name:** " + file_name + "\n\n" + "**📁 Project:** " + projectName + "\n" + "**💾 Size:** " + formatted_size + "\n" + "**📂 Type:** " + fileType + "\n" + "**📅 Uploaded:** " + created_date + "\n" + "**🔄 Last Updated:** " + updated_date + "\n" + "**✅ Status:** Available";
        infoSlide.put("data",infoContent);
        slidesList.add(infoSlide);
        // --- Slide 2: File Actions ---
        actionsSlide = Map();
        actionsSlide.put("type","text");
        actionsSlide.put("title","⚡ Available Actions");
        actionsContent = "**Storage:** " + backend + "\n" + "**Downloadable:** " + if(is_downloadable,"Yes ✅","No ❌");
        actionsSlide.put("data",actionsContent);
        // Add action buttons
        buttonsList = list();
        // View button
        viewButton = Map();
        viewButton.put("label","👁️ View File");
        viewAction = Map();
        viewAction.put("type","open.url");
        viewData = Map();
        if(preview_url != null && preview_url != "")
        {
            viewData.put("web",preview_url);
        }
        else
        {
            viewData.put("web","https://redbooth.com/api/3/files/" + file_id + "/preview");
        }
        viewAction.put("data",viewData);
        viewButton.put("action",viewAction);
        buttonsList.add(viewButton);
        // Download button
        downloadButton = Map();
        downloadButton.put("label","⬇️ Download");
        downloadAction = Map();
        downloadAction.put("type","open.url");
        downloadData = Map();
        if(download_url != null && download_url != "")
        {
            downloadData.put("web",download_url);
        }
        else
        {
            downloadData.put("web","https://redbooth.com/api/3/files/" + file_id + "/download");
        }
        downloadAction.put("data",downloadData);
        downloadButton.put("action",downloadAction);
        buttonsList.add(downloadButton);
        actionsSlide.put("buttons",buttonsList);
        slidesList.add(actionsSlide);
        // Add slides to response
        response.put("slides",slidesList);
        // Main chat text with elegant summary
        response.put("text","\"" + file_name + "\" in " + projectName);
        return response;
    }
    else
    {
        // Error: File retrieval failed
        errorMessage = "Unable to retrieve file";
        if(api_response.containKey("error"))
        {
            errorDetail = api_response.get("error");
            if(errorDetail.containKey("message"))
            {
                errorMessage = errorDetail.get("message");
            }
        }
        // Build error response with modern card structure
        response = Map();
        // === Card Header ===
        card = Map();
        card.put("title","❌ File Retrieval Failed");
        card.put("theme","modern-inline");
        response.put("card",card);
        // === Slides ===
        slidesList = list();
        // --- Error Slide ---
        errorSlide = Map();
        errorSlide.put("type","text");
        errorSlide.put("title","⚠️ Error Details");
        errorSlide.put("data","**What happened:**\n" + errorMessage + "\n\n**Next steps:**\n• Verify the file exists\n• Check your permissions\n• Ensure the file hasn't been deleted\n• Try again in a few moments");
        slidesList.add(errorSlide);
        // Add slides to response
        response.put("slides",slidesList);
        // Main error text
        response.put("text","❌ **Unable to Retrieve File**\n\n" + errorMessage);
        return response;
    }
}
else if(active_tab.containsIgnoreCase("notes"))
{
    splitList = active_tab.toList("|");
    note_id = splitList.get(1);
    parameter = Map();
    parameter.put("id",note_id);
    headers = Map();
    headers.put("Content-Type","application/json");
    api_response = invokeurl
    [
        url :"https://redbooth.com/api/3/notes/" + note_id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    if(api_response.size() != 0 && api_response.get("id") > 0)
    {
        note_name = api_response.get("name");
        note_id = api_response.get("id");
        note_content = api_response.get("content");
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
        updated_timestamp = updated_at.toLong() * 1000;
        created_date = created_timestamp.toTime().toString("MMMM dd, yyyy");
        updated_date = updated_timestamp.toTime().toString("MMM dd, yyyy • hh:mm a");
        // Prepare content preview
        contentPreview = note_content;
        if(contentPreview.length() > 500)
        {
            contentPreview = contentPreview.subString(0,500) + "...\n\n_💡 Content truncated for preview_";
        }
        // Build response with modern card structure
        response = Map();
        // === Card Header ===
        card = Map();
        card.put("title","📝 Note Created Successfully");
        card.put("theme","modern-inline");
        response.put("card",card);
        // === Slides ===
        slidesList = list();
        // --- Slide 1: Note Information ---
        infoSlide = Map();
        infoSlide.put("type","text");
        infoSlide.put("title","✨ Note Details");
        infoContent = "**Note Name:** " + note_name + "\n\n" + "**📁 Project:** " + projectName + "\n" + "**📅 Created:** " + created_date + "\n" + "**🔄 Last Updated:** " + updated_date + "\n" + "**✅ Status:** Active & Ready";
        infoSlide.put("data",infoContent);
        slidesList.add(infoSlide);
        // --- Slide 2: Content Preview ---
        contentSlide = Map();
        contentSlide.put("type","text");
        contentSlide.put("title","📄 Content Preview");
        if(contentPreview.length() > 0)
        {
            contentSlide.put("data","```\n" + contentPreview + "\n```");
        }
        else
        {
            contentSlide.put("data","_📭 No content available_");
        }
        slidesList.add(contentSlide);
        // Add slides to response
        response.put("slides",slidesList);
        // Main chat text with elegant summary
        response.put("text","✅ **Note Created Successfully**\n\n" + "\"" + note_name + "\" has been added to " + projectName);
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
        // Build error response with modern card structure
        response = Map();
        // === Card Header ===
        card = Map();
        card.put("title","❌ Note Creation Failed");
        card.put("theme","modern-inline");
        response.put("card",card);
        // === Slides ===
        slidesList = list();
        // --- Error Slide ---
        errorSlide = Map();
        errorSlide.put("type","text");
        errorSlide.put("title","⚠️ Error Details");
        errorSlide.put("data","**What happened:**\n" + errorMessage + "\n\n**Next steps:**\n• Verify all required fields are filled\n• Check your permissions\n• Ensure the project exists\n• Try again in a few moments");
        slidesList.add(errorSlide);
        // Add slides to response
        response.put("slides",slidesList);
        // Main error text
        response.put("text","❌ **Unable to Create Note**\n\n" + errorMessage);
        return response;
    }
}
if(active_tab.containsIgnoreCase("project"))
{
    splitList = active_tab.toList("|");
    project_id = splitList.get(1);
    parameter = Map();
    parameter.put("id",project_id);
    headers = Map();
    headers.put("Content-Type","application/json");
    response_url = invokeurl
    [
        url :"https://redbooth.com/api/3/projects/" + project_id
    type :GET
    parameters:parameter
    headers:headers
    connection:"redbooth1"
    ];
    projectName = response_url.get("name");
    projectId = response_url.get("id");
    projectDescription = ifnull(response_url.get("description"),"No description available");
    isArchived = response_url.get("archived");
    isTrackingTime = response_url.get("tracks_time");
    isPublic = ifnull(response_url.get("public"),false);
    statusText = if(isArchived,"**ARCHIVED** 📦","**ACTIVE** ✅");
    visibilityText = if(isPublic,"Public 🌐","Private 🔒");
    timeTrackText = if(isTrackingTime,"Enabled ⏱️","Disabled ❌");
    creationDate = response_url.get("created_at");
    created_timestamp = creationDate.toLong() * 1000;
    created_date = created_timestamp.toTime().toString("MMMM dd, yyyy");
    response = Map();
    // Card Header
    if(projectName.length() > 88)
    {
        projectName = projectName.subString(0,88) + "..";
    }
    card = Map();
    card.put("title","Project: " + projectName);
    card.put("icon","https://shorturl.at/eixX7");
    card.put("theme","modern-inline");
    response.put("card",card);
    // Slides Container
    slidesList = List();
    // --- Slide 1 (Rich Text Data) ---
    slide1 = Map();
    slide1.put("type","text");
    // Rich Text Details
    dataText = "*Status:* " + statusText + "\n" + "*Visibility:* " + visibilityText + "\n" + "*Time Tracking:* " + timeTrackText + "\n" + "*Created On:* " + created_date + "\n\n" + "*Description:*\n" + projectDescription;
    slide1.put("data",dataText);
    slidesList.add(slide1);
    // Add Slides to Response
    response.put("slides",slidesList);
    // Chat Summary
    response.put("text","Details for **" + projectName + "** are available in the card above.");
    return response;
}
if(active_tab.containsIgnoreCase("comment"))
{
    splitList = active_tab.toList("|");
    comment_id = splitList.get(1);
    headers = Map();
    headers.put("Content-Type","application/json");
    api_response = invokeurl
    [
        url :"https://redbooth.com/api/3/comments/" + comment_id
    type :GET
    headers:headers
    connection:"redbooth1"
    ];
    info api_response;
    if(api_response.get("id") != null)
    {
        comment_body = api_response.get("body");
        comment_body_html = api_response.get("body_html");
        created_at = api_response.get("created_at");
        updated_at = api_response.get("updated_at");
        user_id = api_response.get("user_id");
        project_id = api_response.get("project_id");
        target_id = api_response.get("target_id");
        target_type = api_response.get("target_type");
        // Clean HTML content for safe display
        clean_content = comment_body_html.replaceAll("<[^>]*>","").replaceAll("&nbsp;"," ").replaceAll("&amp;","&").replaceAll("&lt;","<").replaceAll("&gt;",">").trim();
        // Format dates elegantly - Convert Unix timestamp (seconds) to milliseconds
        created_timestamp = created_at.toLong() * 1000;
        updated_timestamp = updated_at.toLong() * 1000;
        created_date = created_timestamp.toTime().toString("MMMM dd, yyyy");
        updated_date = updated_timestamp.toTime().toString("MMM dd, yyyy • hh:mm a");
        // === Fetch User Name ===
        userName = "Unknown User";
        try
        {
            userResponse = invokeurl
            [
                url :"https://redbooth.com/api/3/users/" + user_id
            type :GET
            headers:{"Content-Type":"application/json"}
            connection:"redbooth1"
            ];
            firstName = ifnull(userResponse.get("first_name"),"");
            lastName = ifnull(userResponse.get("last_name"),"");
            userName = (firstName + " " + lastName).trim();
            if(userName.length() == 0)
            {
                userName = ifnull(userResponse.get("email"),"Unknown User");
            }
        }
        catch (e)
        {
            userName = "Unknown User";
        }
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
        // === Fetch Target Name ===
        targetName = "Unknown Target";
        try
        {
            if(target_type.equalsIgnoreCase("task"))
            {
                targetResponse = invokeurl
                [
                    url :"https://redbooth.com/api/3/tasks/" + target_id
                type :GET
                headers:{"Content-Type":"application/json"}
                connection:"redbooth1"
                ];
                targetName = ifnull(targetResponse.get("name"),"Unknown Task");
            }
            else if(target_type.equalsIgnoreCase("conversation"))
            {
                targetResponse = invokeurl
                [
                    url :"https://redbooth.com/api/3/conversations/" + target_id
                type :GET
                headers:{"Content-Type":"application/json"}
                connection:"redbooth1"
                ];
                targetName = ifnull(targetResponse.get("name"),"Unknown Conversation");
            }
            else
            {
                targetName = target_type + " (No name available)";
            }
        }
        catch (e)
        {
            targetName = "Unknown " + target_type;
        }
        // Build response with modern card structure
        response = Map();
        // === Card Header ===
        card = Map();
        card.put("title","💬 Comment Details");
        card.put("theme","modern-inline");
        response.put("card",card);
        // === Slides ===
        slidesList = list();
        // --- Slide 1: Metadata Overview ---
        metadataSlide = Map();
        metadataSlide.put("type","text");
        metadataSlide.put("title","📋 Information");
        metadataContent = "**Created:** " + created_date + "\n" + "**Last Updated:** " + updated_date + "\n\n" + "**👤 Author:** " + userName + "\n" + "**📁 Project:** " + projectName + "\n" + "**🎯 Target:** " + targetName + " _(" + target_type + ")_";
        metadataSlide.put("data",metadataContent);
        slidesList.add(metadataSlide);
        // --- Slide 2: Comment Content ---
        contentSlide = Map();
        contentSlide.put("type","text");
        contentSlide.put("title","📝 Comment Content");
        if(clean_content.length() > 0)
        {
            preview = clean_content;
            if(preview.length() > 800)
            {
                preview = preview.subString(0,800) + "...\n\n_💡 Content truncated for preview_";
            }
            contentSlide.put("data","```\n" + preview + "\n```");
        }
        else
        {
            contentSlide.put("data","_📭 No content available_");
        }
        slidesList.add(contentSlide);
        // Add slides to response
        response.put("slides",slidesList);
        // Main chat text with elegant summary
        response.put("text","💬 **Comment by " + userName + "**\n\n" + "In project: " + projectName + " • Created on " + created_date);
        return response;
    }
}
else if(active_tab.containsIgnoreCase("list"))
{
    splitList = active_tab.toList("|");
    tasklist_id = splitList.get(1);
    headers = Map();
    headers.put("Content-Type","application/json");
    api_response = invokeurl
    [
        url :"https://redbooth.com/api/3/task_lists/" + tasklist_id
    type :GET
    headers:headers
    connection:"redbooth1"
    ];
    info api_response;
    tasklist_name = api_response.get("name");
    created_at = api_response.get("created_at");
    updated_at = api_response.get("updated_at");
    project_id = api_response.get("project_id");
    tasks_count = ifnull(api_response.get("tasks_count"),0);
    archived_tasks = ifnull(api_response.get("archived_tasks_count"),0);
    archived = ifnull(api_response.get("archived"),false);
    deleted = ifnull(api_response.get("deleted"),false);
    completed_at = api_response.get("completed_at");
    start_on = api_response.get("start_on");
    finish_on = api_response.get("finish_on");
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
    updated_timestamp = updated_at.toLong() * 1000;
    created_date = created_timestamp.toTime().toString("MMMM dd, yyyy");
    updated_date = updated_timestamp.toTime().toString("MMM dd, yyyy • hh:mm a");
    // Format start and finish dates with proper validation
    if(start_on == null || start_on == "")
    {
        start_on = "-";
    }
    if(finish_on == null || finish_on == "")
    {
        finish_on = "-";
    }
    // Calculate task statistics
    active_tasks = tasks_count - archived_tasks;
    // Determine status
    statusText = "Active ✅";
    if(archived)
    {
        statusText = "Archived 📦";
    }
    else if(deleted)
    {
        statusText = "Deleted 🗑️";
    }
    else if(tasks_count == 0)
    {
        statusText = "Empty 📋";
    }
    else if(completed_at != null && completed_at != "")
    {
        statusText = "Completed 🎉";
    }
    // Build response with modern card structure
    response = Map();
    // === Card Header ===
    card = Map();
    card.put("title","📂 Tasklist Details");
    card.put("theme","modern-inline");
    response.put("card",card);
    // === Slides ===
    slidesList = list();
    // --- Slide 1: Tasklist Information ---
    infoSlide = Map();
    infoSlide.put("type","text");
    if(tasklist_name.length() > 90)
    {
        tasklist_name = tasklist_name.subString(0,89) + "..";
    }
    infoSlide.put("title","✨ Title: " + tasklist_name);
    infoContent = "**📁 Project:** " + projectName + "\n" + "**📅 Created:** " + created_date + "\n" + "**🔄 Last Updated:** " + updated_date + "\n" + "**📊 Status:** " + statusText;
    infoSlide.put("data",infoContent);
    slidesList.add(infoSlide);
    // --- Slide 2: Task Statistics ---
    statsSlide = Map();
    statsSlide.put("type","text");
    statsSlide.put("title","📊 Task Statistics");
    statsContent = "**Total Tasks:** " + tasks_count + "\n" + "**🔄 Active Tasks:** " + active_tasks + "\n" + "**📦 Archived Tasks:** " + archived_tasks + "\n" + "**📅 Start Date:** " + start_on + "\n" + "**🏁 Finish Date:** " + finish_on;
    statsSlide.put("data",statsContent);
    slidesList.add(statsSlide);
    // Add slides to response
    response.put("slides",slidesList);
    // Main chat text with elegant summary
    response.put("text","📂 **" + tasklist_name + "**\n\n" + projectName + " • " + tasks_count + " tasks (" + active_tasks + " active, " + archived_tasks + " archived)");
    return response;
}
active_tab = arguments.get("key");
if(active_tab == "help_next_page_1")
{
    response = Map();
    card = Map();
    card.put("theme","modern-inline");
    response.put("card",card);
    slidesList = list();
    slidesList0 = Map();
    slidesList0.put("type","text");
    slidesList0.put("data","### Redbooth Workspace Management\n" + "Manage core Redbooth features directly within Zoho Cliq.\n\n" + "#### 1. Create Workspace\n" + "Quickly set up a new workspace using the bot command:\n" + "`@Redbooth create workspace`\n" + "_You will be prompted to enter the Workspace Name and Description._\n\n" + "#### 2. Manage Members (Widget)\n" + "Use the interactive widget to control workspace access:\n" + "- **Add:** Invite members using their email address.\n" + "- **View:** Display a current list of all workspace members.\n" + "- **Remove:** Instantly revoke access by selecting a member.\n\n" + "#### 3. Edit Workspace Details (Widget)\n" + "Easily update workspace information:\n" + "- **Name:** Modify the workspace name.\n" + "- **Description:** Update the workspace description.\n\n" + "---\n" + "Access the widget by clicking the **Manage Workspace** action on any Redbooth message card.");
    buttonsList = list();
    buttonsList0 = Map();
    buttonsList0.put("label","Next Page ➡");
    buttonsList0.put("type","+");
    action = Map();
    action.put("type","invoke.function");
    data = Map();
    data.put("name","ViewContent");
    action.put("data",data);
    buttonsList0.put("action",action);
    buttonsList0.put("key","help_next_page_2");
    buttonsList.add(buttonsList0);
    slidesList0.put("buttons",buttonsList);
    slidesList.add(slidesList0);
    response.put("slides",slidesList);
    response.put("text","Page 1");
    response.put("navigation","true");
    return response;
}
if(active_tab == "help_next_page_2")
{
    response = Map();
    card = Map();
    card.put("theme","modern-inline");
    response.put("card",card);
    slidesList = list();
    slidesList0 = Map();
    slidesList0.put("type","text");
    slidesList0.put("data","### 📁 Project Management\n" + "Manage your Redbooth projects directly within Zoho Cliq.\n\n" + "#### 1. Create Project\n" + "Start a new project using the bot command:\n" + "`@Redbooth create project`\n" + "_You will be prompted to enter all required details._\n\n" + "#### 2. View Projects\n" + "Access a complete list of your projects:\n" + "`@Redbooth show projects`\n" + "_View project status, members, and other details._\n\n" + "#### 3. Manage & Delete Project (Widget)\n" + "Use the interactive widget for seamless project control:\n" + "- **Update:** Edit project title, description, and due dates.\n" + "- **Assign:** Add or remove project members.\n" + "- **Delete:** Remove the project entirely using widget controls.\n\n" + "---\n" + "Access the widget by clicking the **Manage Project** action on the project’s message card.");
    buttonsList = list();
    buttonsList0 = Map();
    buttonsList1 = Map();
    buttonsList1.put("label","Previous Page ");
    buttonsList1.put("type","+");
    action = Map();
    action.put("type","invoke.function");
    data = Map();
    data.put("name","ViewContent");
    action.put("data",data);
    buttonsList1.put("action",action);
    buttonsList1.put("key","help_next_page_1");
    buttonsList0.put("label","Next Page ➡");
    buttonsList0.put("type","+");
    action = Map();
    action.put("type","invoke.function");
    data = Map();
    data.put("name","ViewContent");
    action.put("data",data);
    buttonsList0.put("action",action);
    buttonsList0.put("key","help_next_page_3");
    buttonsList.add(buttonsList1);
    buttonsList.add(buttonsList0);
    slidesList0.put("buttons",buttonsList);
    slidesList.add(slidesList0);
    response.put("slides",slidesList);
    response.put("text","Page 2");
    response.put("navigation","true");
    return response;
}
if(active_tab == "help_next_page_3")
{
    response = Map();
    card = Map();
    card.put("theme","modern-inline");
    response.put("card",card);
    slidesList = list();
    slidesList0 = Map();
    slidesList0.put("type","text");
    slidesList0.put("data","### 📋 Tasklists &  Tasks\n" + "Manage Redbooth tasklists and tasks directly within Zoho Cliq.\n\n" + "#### 1. Tasklist Management (Widget / View)\n" + "Organize and structure your work by managing tasklists:\n" + "- **Create:** Use the widget to create a new tasklist under a project.\n" + "- **Update:** Edit the tasklist title or details via the widget.\n" + "- **View:** Display all tasklists organized by project.\n" + "- **Delete:** Remove a tasklist using the **Delete** action on the message card.\n\n" + "#### 2. Task Management (Widget / Message Card)\n" + "Control individual tasks efficiently:\n" + "- **Create:** Add a new task, set due dates, and assign members using the widget.\n" + "- **Update:** Modify task name, description, due date, and assignee.\n" + "- **View:** See all tasks within each tasklist.\n" + "- **Delete:** Remove a task using the **Delete** action on the task's message card.\n\n" + "---\n" + "Tasklist and task management widgets are accessible from the actions menu on their respective message cards.");
    buttonsList = list();
    buttonsList0 = Map();
    buttonsList1 = Map();
    buttonsList1.put("label","Previous Page ");
    buttonsList1.put("type","+");
    action = Map();
    action.put("type","invoke.function");
    data = Map();
    data.put("name","ViewContent");
    action.put("data",data);
    buttonsList1.put("action",action);
    buttonsList1.put("key","help_next_page_2");
    buttonsList0.put("label","Next Page ➡");
    buttonsList0.put("type","+");
    action = Map();
    action.put("type","invoke.function");
    data = Map();
    data.put("name","ViewContent");
    action.put("data",data);
    buttonsList0.put("action",action);
    buttonsList0.put("key","help_next_page_4");
    buttonsList.add(buttonsList1);
    buttonsList.add(buttonsList0);
    slidesList0.put("buttons",buttonsList);
    slidesList.add(slidesList0);
    response.put("slides",slidesList);
    response.put("text","Page 3");
    response.put("navigation","true");
    return response;
}
if(active_tab == "help_next_page_4")
{
    response = Map();
    card = Map();
    card.put("theme","modern-inline");
    response.put("card",card);
    slidesList = list();
    slidesList0 = Map();
    slidesList0.put("type","text");
    slidesList0.put("data","### 🤖 Redbooth AI Assistant\n" + "Your workspace companion for quick insights, smart search, and team guidance.\n\n" + "#### ⭐ Main Features\n" + "- **Project Analysis:** Get instant summaries and insights.\n" + "- **Smart Task Search:** Find tasks using simple keywords.\n" + "- **Team Workload:** Check team capacity and performance.\n" + "- **Risk Detection:** Spot delays, blockers, and issues early.\n" + "- **Meeting Prep:** Get completed, blocked, and upcoming items.\n" + "- **Trend Analysis:** View progress over 7/30/90 days.\n" + "- **AI Suggestions:** Receive helpful next-step recommendations.\n\n" + "---\n" + "### 🔄 Activity List\n" + "Track all recent workspace activities—including project updates, task changes, and team actions—in a single organized view.");
    buttonsList = list();
    buttonsList0 = Map();
    buttonsList1 = Map();
    buttonsList1.put("label","Previous Page ");
    buttonsList1.put("type","+");
    action = Map();
    action.put("type","invoke.function");
    data = Map();
    data.put("name","ViewContent");
    action.put("data",data);
    buttonsList1.put("action",action);
    buttonsList1.put("key","help_next_page_3");
    buttonsList.add(buttonsList1);
    slidesList0.put("buttons",buttonsList);
    slidesList.add(slidesList0);
    response.put("slides",slidesList);
    response.put("text","Page 4");
    response.put("navigation","true");
    return response;
}
return Map();
