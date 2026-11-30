# A Markdown File where all members of the team will notate what they did over the course of the week.

# Week 1 (Oct 7-13):
yuming7: part of story mockup(admin), most of UML(admin), half of crc card(admin), half of backlog/risk management(admin).  

leighanbaroro12: most of story mockup(admin), parts of UML(admin), half of crc card(admin), half of backlog/risk management(admin).  

Peter: Implemented first drafts of product backlog Story Points and Risk Levels. Implemented mock-ups of Campsites list view and Past Messages view of Campsite Owner version of app. 

Nick: all of the entrant UI storyboard. 

Mies: Did all the entrant backlog/risk management, started on the entrant CRC cards

Salix: Worked on Owner UI mockup

# Week 2 (Oct 14-20):

Mies: Finished up entrant CRC cards and helped make entrant storyboard

Peter: Updated Owner UI Mockup with more pages, Created and updated Owner CRC cards, Updated CRCs to include known attributes, updated backlog designating certain items to be completed by the halfway point, Created Owner Campsite Creation and Owner Messaging storyboards.  


Yuming: refined admin crc cards

Leighan: Refined the Admin UI Mockup, created admin storyboard sequence, helped designate certain admin stories to be completed by the halfway point

Salix: Worked on Owner storyboards

Nick: worked on Entrant storyboard sequence, and some minor modifications to UI.

# Week 3:

Mies: Doing campsiteSearch, entrant, lottery, lotteryList, lotteryDrawer and user, but they are barebones missing some functions because I am still missing some classes

Leighan: Doing admin class, admin home screen UI, implementing things related to message: classes, screens, etc.

Yuming: doing admin class, doing profile class, profile list class, admin profile screen, confirm delete dialog, browse and remove profile

Nick: making UI elements, such as initial start screen *lacks functionality*. made our "skeleton" for other UI elements, changed the colors to match our mockups.

Peter: Added Campsite and campsiteList classes. Added views for campsite that implement most campsite addition and campsite detail viewing elements (proper testing is still needed and images still need implementation)

Salix: Start implementing the lottery menus: view lotteries, add lottery (basic details)

# Week 4:
Yuming: delete and view campsite(admin)

Mies: Doing the view reservations pages, as well as made a date picker to make bookings. Redid the user storage, and made an entrant able to leave an active lottery. Made the campsite search index the firestore, and you can look at campsitedetails by clicking on the cards (now broken but used to be able to). Made tests for Entrant items, refined comments, made cards for active lotteries, won lotteries, lost lotteries, and active reservations, users can leave/dismiss these, but not actually book anything yet.

Peter: Implemented proper Navcontroller data passing to keep track of the Uuid of the logged in User, implemented OwnerMenu, CampsiteList, CampsiteDetail, and Campsiteinput screens. Verified proper input of campsite elements such as images, name, etc. (except for date, still figuring that out.) Verified input campsites go to firestore. (small bugs still present.)

Leighan: Implemented classes relating to messages and notifications, and also made screens related to it for admin view. Also did UI tests for it.

Nick: search bar with filters mostly finished - filter by dates, now working on account creation 

Salix: Added the basic implementation of the lottery screens and navigation

# Week 5:

Peter: I implemented a general date picker for picking availability in the campsite creation. I updated old UI mockups and diagrams to better reflect the current content and to address TA concerns. I worked on the UML class diagram, and worked on some UI issues to make things more consistent.

Salix: Finished lottery creation and editing, added tests

yuming: help with uml(admin potion), image test and image browse and delete class, search bar class, search bar test

Leighan: Got the basics down for admin switching modes, violation detectors for owners,reviews, and ratings, and the appropiate reporting system.

Nick: account creation + edit + deletion mostly complete (just gotta add profile pics). pivoting back to filter by dates.  

Mies: Reservation stuff fleshed out on entrant side, entrants can now see their reservations and take action on them. Some visual changes as well

# Week 6:

Salix: Implemented the owner lottery notifications (send and previous sent list) and multi owner lotteries

Leighan: Finished the violation detectors for owners, reviews and ratings. 

Nick: Finished implementing profile pictures, should finish filter by dates soon. 

yuming: add image test, put in report button 

Mies: Worked on how past and current reservations and lotteries are displayed to users, and user interactions with them

Peter: Added QR code functionality and scanning (Needs testing), I added map functionality to choose locations (It has a small scroll bug). Added ability to view current, past, and cancelled reservations

# Week 7:

Nick: in-app notifications freshened up the UI for search bar, all filters working and now more compact. 

Mies: made ratings screens, booking confirmation screen, bug fixes with lotteries and reservations showing up in wrong places, and did a bunch of ui fixes/changes throughout the whole app, such as the campsite detail screen. I made tests for the entrant side of the app as well, worked on the UML

Leighan: Finished the deletion of ratings,reviews and campsite owners who violate the app policy. Refined the admin UI. Fixed bugs from admin side - switching modes feature, etc.

Salix: Finished sending notifications, refined lottery screens, added new storyboard

yuming: add qr code to so it can be displayed, add report buttons, add tests to report button, clear issues

Peter: Fixed QR bugs and map bugs. Implemented messaging system, implemented notifications seen on Phone menu, Updated test cases and created new ones, Updated Owner elements on UML. Updated User campsite and User message scenarios to better reflect UI. Updated Ui Mockup to better reflect new UI
