
response = Map();
// Card
card = Map();
card.put("title","Redbooth Help");
card.put("icon","https://shorturl.at/1VnOv");
card.put("theme","modern-inline");
response.put("card",card);
// Slides List
slidesList = List();
slide1 = Map();
slide1.put("type","text");
slide1.put("data","Welcome to the Redbooth in Zoho Cliq\nCollaborate seamlessly with your Redbooth workspace inside Zoho Cliq. View project details, track progress, and stay aligned with your team.");
// Buttons list
slide1ButtonsList = List();
/* ------------ Next Page Button ------------ */
button0 = Map();
button0.put("label","Next Page ➡");
button0.put("type","invoke.function");
action0 = Map();
action0.put("type","invoke.function");
data0 = Map();
data0.put("name","ViewContent");
action0.put("data",data0);
button0.put("action",action0);
button0.put("key","help_next_page_1");
slide1ButtonsList.add(button0);
/* ------------ Webhook Button ------------ */
button1 = Map();
button1.put("label","Generate Webhooks");
button1.put("type","invoke.function");
action1 = Map();
action1.put("type","invoke.function");
data1 = Map();
data1.put("name","webhook");
data1.put("owner","developer@example.com");
action1.put("data",data1);
// Confirmation Dialog
confirm1 = Map();
confirm1.put("title","Generate Webhooks?");
confirm1.put("description","This will generate a webhook token and connect your GitLab project.");
action1.put("confirm",confirm1);
button1.put("action",action1);
button1.put("key","generate_webhook_btn");
slide1ButtonsList.add(button1);
// Attach Buttons
slide1.put("buttons",slide1ButtonsList);
// Add slide
slidesList.add(slide1);
response.put("slides",slidesList);
// Text
response.put("text","Hello [" + user.get("first_name") + "](zohoid:" + user.get("zoho_user_id") + ") 👋\n\nLooking to manage your **Redbooth workspace** right inside Zoho Cliq? You're in the right place!\n\nThis bot helps you collaborate effortlessly by allowing you to access and manage:\n• Workspaces\n• Projects\n• Notes\n• Tasks\n• Comments\n• Files\n\nBoost your productivity with seamless integration — all inside Zoho Cliq!");
// Return
return response;
