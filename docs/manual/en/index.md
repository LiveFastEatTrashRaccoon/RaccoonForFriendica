# User manual

Welcome to the User Manual of Raccoon for Friendica! This guide contains an explanation of the most
important features of the app and intends to be a near-exhaustive guide to all what you can (and
can't) do from the app.

## Introduction

**Friendica** is social platform, and it has all the features you would expect from a piece of
software of this category, you can:

- see the timeline of posts created by other users;
- follow an hashtag and see all the posts containing it;
- create new top-level posts or replies to other's posts or schedule them for later (and edit or
  delete your ones);
- like or dislike posts;
- save posts to bookmarks;
- re-share posts;
- follow or unfollow other users, see their profile and subscribe for notifications about their
  activity;
- edit your own profile and accept/reject your follow requests;
- create your customized feeds;
- see trending hashtags, posts or links (and follow suggestions);
- globally search for hashtags, posts or users;
- mute or block users to filter out contents you don't like (and undo these actions);
- report posts and users to administrators, etc.

On top of that, Friendica has a series of interesting features which make it stand out among other
similar federated platforms:

- you can publish long and formatted posts (with a BBCode-based syntax) and add a title for each
  post besides the spoiler;
- it supports ActivityPub's "group" entities, i.e. special kind of accounts which automatically
  re-distribute all contents mentioning them to subscribers and work like forums;
- it has the concept of user-defined lists or _Circles_, which can also be used as a target
  for publication (outbound) and not only as customized feeds (inbound);
- direct messages: you can directly send a message to one of your followed users and have a private
  conversation;
- image gallery: you can upload photos and organize them into albums, moreover you can easily
  insert them into your posts taking them from the catalog;
- event calendar: you can create events and make them visible to your followers or see the events
  that have been shared with you;
- it supports quoting posts inside other posts (AKA _cross-posting_);
- you can import RSS feeds so that you can follow them as regular accounts and re-share their posts;
- you can delegate the management of an account to one or more other accounts and easily create
  independent accounts;
- and, of course, [much more](https://friendi.ca/about/features).

All these features can be accessed using the official web application, but a lot of them are also
open to third-party apps using their public APIs.

Raccoon intends to do just that: use the APIs to create a multiplatform client targeting Android
and Desktop (JVM/Linux), with experimental iOS support. Since it uses (mostly) the Mastodon-like
APIs exposed by the backend, the app is also compatible with Mastodon instances and derivatives
(Friendica-specific features like the calendar or direct messages will not be displayed).

!!! warning "Disclaimer: unimplemented features"

    The following features are either not implemented or partially implemented due to some lack of
    support for third-party clients:

    - creating events in the calendar;
    - voting in polls on Friendica (creating and voting in polls are supported on Mastodon and
      compatible derivatives);
    - creating or deleting an account directly inside the app (shortcuts to the instance's web
      sign-up and account deletion pages are provided where available);
    - delegating users or accessing a delegated account;
    - re-sharing posts from imported RSS feeds;
    - automatically re-sharing posts from followed users;
    - admin moderation tools (accessing incoming reports, purging contents, banning users, etc.).

    If you want to access those features you will have to use the web interface, except for polls on
    Friendica which are not yet supported via API (it is a
    known [issue](https://github.com/friendica/friendica/issues/11093)).

    This disclaimer does not mean at all these features will never be supported. For example, in the
    beginning the app could not support embedded images within post bodies, but the backend devs
    made a great job and changed the API response in order to make it possible for any app (not just
    Raccoon!) to display them properly.

## UI general structure

The application UI adapts to the available screen size (compact mobile screens vs. expanded tablet
and desktop windows) and is divided into three main parts:

- the navigation drawer:
  - on compact screens, a modal drawer (accessible from the hamburger menu in the top-start corner
    or with a swipe gesture from the start direction), containing your user and instance name if
    you're logged in (tapping the header opens your own [profile](#profile)) or just the instance
    name in anonymous mode, followed by shortcuts to secondary app sections (e.g. settings, circles,
    or node info pages);
  - on expanded screens (tablets and desktop), a permanent collapsible navigation drawer that
    replaces the bottom navigation bar and provides direct access to both top-level and secondary
    sections;
- the bottom navigation bar (on compact screens only), containing shortcuts for the most important
  app sections (Timeline, Explore, Inbox and Profile), visible only in top-level screens;
- the main content, which is usually structured in the following way:
  - a top bar containing:
    - a navigation icon (the hamburger or back button) in the start corner;
    - the screen title;
    - one or more (optional) actions in the end corner or a drop-down "⋮" menu (on expanded screens,
      primary actions that appear as floating action buttons on mobile are placed as buttons in the
      top bar);
  - the screen content (on expanded screens, list-detail screens such as timelines with post details
    or circles with their members can be displayed side-by-side in a two-pane layout);
  - an optional bottom bar (e.g. formatting toolbar and/or text field).

The totality of the components used come from the [Material 3](https://m3.material.io/) design
system.

## Timeline

The timeline section contains a series of posts that belong to either a default feed or a custom
feed.

There are three default feed types:

- **Local** (i.e. posts that have been created or re-shared on the instance you are connecting to);
- **All** (i.e. posts coming from your instance plus all the federated instances);
- **Subscriptions** (only for logged users: posts created or re-shared by accounts you are following
  or
  which contain one or more hashtags you are following).

Custom feeds, on the other hand, can be:

- any of your [user-defined lists](#circles);
- a channel, i.e. predefined aggregations e.g. "For you", "Discover", "Followers", "Images", etc.
  (Friendica-specific);
- any of the groups you are following (Friendica-specific).

You can customize which feeds appear in the timeline selector and their order from **Configure
timeline types** in the [application settings](#application-settings).

Every item in the timeline has the following structure:

- re-share or reply indication (user who re-shared and original poster);
- author (avatar, display name, username, and optional source platform indicator);
- creation date;
- title (only from sources which allow it like Friendica or Lemmy);
- spoiler text (optional);
- textual content (visible if no spoiler or spoiler expanded);
- attachments (images, videos, audio players, or polls — interactive on Mastodon and derivatives,
  read-only on Friendica);
- quoted post (if the post quotes another post, tapping the embedded quote opens its detail);
- preview card (additional preview content or external URL).

If the content of a post contains a hashtag you will be able to open the
corresponding [screen](#hashtag-feed) and if it contains a mention you will be able to open the
corresponding [profile](#user-profile).

Using the footer buttons, you will be able to perform the following post interactions:

- reply;
- re-share (boost — a confirmation prompt is shown when re-sharing an old post);
- add to favorites;
- dislike (only on Friendica);
- add to bookmarks.

and see the number of replies, re-shares, favorites and whether it is in your bookmarks or not.

Moreover, from each single post it is possible to:

- access the [profile](#user-profile) of all users involved (author, re-sharer or original poster);
- enter the [post detail](#post-detail) screen;
- open a drop-down action menu to:
  - share it via the system share mechanism;
  - open it in the browser;
  - copy its URL to the clipboard;
  - copy its title and content to clipboard;
  - mute its author indefinitely or for a limited amount of time;
  - block its author;
  - report it or its author to administrators;
  - quote it (cross-posting on Friendica, or native quoted post on Mastodon and compatible backends
    when permitted by the post's quote policy);
  - pin or unpin it on your profile (only if you are the author);
  - open a "Details" screen with the raw source and additional information;
  - edit or delete it (only if you are the author);
  - translate the post content if its language is different from the current one (using the
    instance's built-in translation service or a custom LibreTranslate server configured in
    [application settings](#application-settings), with an option to switch back to the original
    text);
  - add a [shortcut](#shortcuts) to the instance where the post belongs (if it is different from
    the current one).

<div style="text-align: center;">
  <img width="310" alt="timeline screen" src="../images/timeline.png" />
  <img width="310" alt="timeline with mute user dialog" src="../images/mute_bottom_sheet.png" />
</div>

## Post detail

In this screen you will be able to see a post in its context (with ancestors until the root post
and all descendants).

Moreover, you can see the number of re-shares, favorites, and quotations, and open the list of
users who re-shared the post or added it to their favorites.

Apart from that, this screen is very similar to a regular [timeline](#timeline), and allows you to
perform the same actions and open user profiles or other post details.

If you open a post detail from a timeline-like screen (Home, Explore, Search, Favorites, Bookmarks,
list content, hashtag timeline, user detail) you will be able to navigate to the previous or next
post in the sequence with horizontal swipe gestures. On expanded screens (tablets and desktop), post
details can be displayed alongside the post list in a two-pane layout.

<div style="text-align: center;">
  <img width="310" alt="post detail screen" src="../images/post_detail.png" />
</div>

## Image detail

From a video or image attachment, you can open the full-screen media viewer. For images,
pinch-to-zoom and panning are enabled by default, and double-tapping toggles zoom in and out. When a
post has multiple attachments, you can swipe horizontally between them.

From the top bar action menu, you can download the attachment to your device, share it as a file or
as a URL and, for images, adjust the aspect ratio in case it is not displaying correctly.

<div style="text-align: center;">
  <img width="310" alt="zoomable image detail screen" src="../images/image_detail.png" />
</div>

## User profile

The purpose of the user profile is to display information about a specific user and access the set
of contents they have created. There are two flavours of this screen: _classic mode_ (for regular
users) and _forum mode_ (for group accounts).

### Classic mode

The screen is made up by two parts:

- a header containing display name, username, banner and avatar, number of following/followers (from
  which you can open the user list), bio and custom fields;
- the list of posts created by the user, which has the following sections:
  - **Posts** list of top-level posts by the user;
  - **Posts & replies** all posts including replies by the user;
  - **Media** posts containing media attachments;
  - **Pinned** posts pinned by the user to their profile;

Each item of these lists allows you to access its [post detail](#post-detail).

If you are logged, the headers shows the relationship your user has with this user:

- **Mutual** (if you follow each other);
- **Following** (if you follow them);
- **Follows you** (if they follow you);
- **Request sent** (if you sent a follow request which is pending);
- **Request pending** (if you received a follow request from them which is pending);
- no relationship.

If you follow the user, you will also see the notification status (enabled or disabled).

From the top app bar action menu, you can also:

- share the user profile URL;
- block/unblock the user;
- mute/unmute the user (and specify for how long);
- change the rate limit applied to posts from this user (managed in
  [filter management](#filter-management));
- manage [circles](#circles) the user belongs to;
- report the user;
- add a personal note on the user;
- add a [shortcut](#shortcuts) to the user's instance (if it is different from yours);
- switch to [forum mode](#forum-mode) (if it is a group).

You can also start a new post mentioning the user directly from this screen.

<div style="text-align: center;">
  <img width="310" alt="user detail (classic mode) screen" src="../images/user_detail.png" />
</div>

### Forum mode

In forum mode, you will be presented with a group header (showing the group avatar, description,
follower count, and follow/unfollow action) followed by all the top-level posts that have been
re-shared by the group, i.e. the list of topics of this forum. This is a special kind of timeline,
and by tapping on each item you will enter the [thread detail](#thread-detail). You can also publish
a new topic in the group directly from this screen.

From the top app bar action menu, you can also enable or disable notifications for the group, add a
[shortcut](#shortcuts) to its instance, or switch to [classic mode](#classic-mode).

<div style="text-align: center;">
  <img width="310" alt="user detail (forum mode) screen" src="../images/forum_list.png" />
</div>

## Thread detail

This screen is similar to a [post detail](#post-detail) but comments are displayed in a Lemmy-like
layout, i.e. indented according to their nesting level and with a colored bar which makes it easier
to distinguish parent-child relationship between replies.

<div style="text-align: center;">
  <img width="310" alt="thread detail screen" src="../images/thread_detail.png" />
</div>

## Hashtag feed

The hashtag feed is a special kind of [timeline](#timeline) featuring all the posts containing a
given hashtag, and it follows the same structure.

From the top app bar, you will be able to follow or unfollow the hashtag.

<div style="text-align: center;">
  <img width="310" alt="hashtag feed screen" src="../images/hashtag_feed.png" />
</div>

## Favorites & bookmarks

Favorites and bookmarks are special kinds of [timelines](#timeline), and they follow the same
structure.

The only difference is that if you un-favorite or un-bookmark a post it will immediately disappear
from the feed.

<div style="text-align: center;">
  <img width="310" alt="favorites screen" src="../images/favorites.png" />
  <img width="310" alt="bookmarks screen" src="../images/bookmarks.png" />
</div>

## Followed hashtags

This screen contains the list of all hashtags you are following in alphabetical order, and you can
unfollow each one of them.

Each item of this list allows to open the corresponding [feed](#hashtag-feed).

<div style="text-align: center;">
  <img width="310" alt="followed hashtags screen" src="../images/followed_hashtags.png" />
</div>

## Explore

This section allows you to see the most trending content in the instance you are connected to (or on
a foreign instance selected from the top bar "⋮" menu via **Select foreign instance**, with an
option to return **Back to home instance**). The screen is divided into the following sections:

- **Hashtags** contains the list of trending hashtags, with the number of people talking about it
  and a chart about its usage in the last week;<a href="#hashtag-usage-disclaimer">*</a>
- **Posts** list of trending posts;
- **Links** aggregated view of the URLs used most frequently in posts;
- (only for logged users on their home instance) **For you** contains the list of follow suggestions
  for your user.

Opening a hashtag will lead you to the [dedicated feed](#hashtag-feed), opening a post to
its [detail](#post-detail) and opening a user to the corresponding [profile](#user-profile). Opening
a link will either open the external browser or custom tabs depending on the "URL opening mode"
option selected in the [app settings](#application-settings).

<p id="hashtag-usage-disclaimer">
* note that on different backends the number of days may vary from 1 to 7 days depending on the
server
</p>

<div style="text-align: center;">
  <img width="310" alt="explore screen (hashtags section)" src="../images/explore_hashtags.png" />
  <img width="310" alt="explore screen (links section)" src="../images/explore_links.png" />
</div>

## Search

This screen makes it possible to search in the Fediverse: it contains a search field to enter the
query string and a tab selector to choose the desired result type (**Posts**, **Users**,
**Hashtags**, or **Groups**).

**Be careful**: it is not possible to search unless a non-empty query has been inserted.

Opening a hashtag will lead you to the [dedicated feed](#hashtag-feed), opening a post to
its [detail](#post-detail) and opening a user or group to the corresponding
[profile](#user-profile).

<div style="text-align: center;">
  <img width="310" alt="search screen (posts section with 'raccoon' keyword)" src="../images/search.png" />
</div>

## Inbox

This screen contains the list of notifications for the events you have subscribed to, so it is only
available for logged users.

The main content presents the list of notifications, which can be of the following types:

- **Post** a user you enabled notifications for has published a new post;
- **Edit** a post you have re-shared has been modified by its author;
- **Mention** you have been mentioned in a post;
- **Re-share** one of your posts has been re-shared;
- **Favorite** one of your posts has been added to favorites;
- **Follow** someone has started following you;
- **Follow request** someone has sent you a follow request;
- **Poll** a poll you have participated in has expired;
- **Quote** someone quoted one of your posts (you can also revoke the quote directly from the
  notification);
- **Quote update** a post you quoted has been edited by its author.

From the top bar menu it is possible to select/unselect specific categories of notifications to
filter the results displayed in the list.

Moreover, it is possible to:

- mark all notifications as read, by simply refresh the page (which will reset the unread counter);
- dismiss all notifications by using the "Done all" button in the top bar.

**Be careful**: after being dismissed notifications are cleared from the server, and you will not be
able to browse the list anymore!

Tapping on each item of the list, it is possible to open the [user profile](#user-profile)
or [post detail](#post-detail).

<div style="text-align: center;">
  <img width="310" alt="inbox screen" src="../images/inbox.png" />
</div>

## Profile

If you are running the app in anonymous mode, the Profile screen contains the Login button to start
the authentication flow. If, on the other hand, you are already logged in, it looks similar to a
regular [user profile](#user-profile) but has some additional actions specific for your user.

If you have multiple accounts, in the top app bar you will find a "Manage account" button to switch
between one another with a bottom sheet.

### Login

The most common way to log-in to federated platforms like Friendica or Mastodon is OAuth2, i.e. a
web-based flow thanks to which the app is granted a token to perform a set of specific operations on
behalf of the user (e.g. creating posts, follow a user, get the subscription timeline).

This method is recommended because:

- your username/password never go outside browser and remain unknown to all third-party subjects
  (including the Raccoon app);
- it has finer-grained access levels, meaning you can control the various _scopes_ each individual
  token can be used for;
- tokens can be revoked at any time, making it easier to mitigate potentially unwanted accesses.

Friendica back-ends, in turn, allow users to authenticate calls using the Basic HTTP standard, which
requires users credentials (username and password) to be known to the third-party app using it.

The login flow involves two of these steps:

- an introductory screen where you choose your platform and login mode (the double choice
  OAuth2/HTTP Basic is only available on Friendica)
- the instance selection (only for OAuth2) where you have to specify the server to connect to; for
  Friendica you have the possibility to choose from a drop-down menu or you can manually enter the
  domain, for all other platforms you will have to manually enter the server domain (
  e.g. `mastodon.social`);
- the instance and credentials input (only for HTTP Basic) where you have to select your Friendica
  instance (from a drop-down list or entering it manually) and insert your credentials.

If you do not have an account, you can use the **Sign up now!** link on the login screen to open
the instance's registration page in the browser, then log in from the app.

<div style="text-align: center;">
  <img width="310" alt="login intro screen" src="../images/login_1.png" />
  <img width="310" alt="select instance screen" src="../images/login_2.png" />
  <img width="310" alt="select instance screen" src="../images/login_3.png" />
</div>

### One's own user detail

As previously stated, this screen looks very similar to a regular [user profile](#user-profile).
In the header, instead of the relationship/notification buttons you will find an "Edit profile"
button to open your [profile preferences](#profile-settings).

<div style="text-align: center;">
  <img width="310" alt="profile screen" src="../images/profile.png" />
</div>

## User list

This screen contains a generic list of users; it can be opened either from
the [post detail](#post-detail) (to see who added a post to favorites or re-shared it) or from
the [user profile](#user-profile) (to see who is following or followed by a given user). It displays
the avatar, display name and username of users plus the corresponding relationship status.

You can use the follow/send request/mutuals button to modify your relationship with the given
account. When viewing your own followers or following list, you can also export the list from the
top bar "⋮" menu.

<div style="text-align: center;">
  <img width="310" alt="user list screen (profile following)" src="../images/user_list.png" />
</div>

## Follow requests

If in your [profile settings](#profile-settings) you have enabled manual approval for follow
requests, this screen contains the list of pending follow request you have received.

For each one of the items you can either accept or reject the request, as well as open the
corresponding [user profile](#user-profile).

<div style="text-align: center;">
  <img width="310" alt="follow request screen" src="../images/follow_requests.png" />
</div>

## Node info

This screen contains some information about the current instance you are connected to:

- banner image;
- domain;
- description;
- contact account;
- list of rules members of this server have to comply with;
- backend type and software version.

<div style="text-align: center;">
  <img width="310" alt="node info screen" src="../images/node_info.png" />
</div>

## App information

This dialog contains more information about the app:

- version name and code;
- a button to open a feedback form;
- a link to the GitHub main page of the app;
- a link to the project's blog;
- a shortcut to the Friendica discussion group for the app;
- a link to the project's Matrix room;
- a link to this user manual.

Moreover, this dialog is the entry point for two informative screens:

- an acknowledgements page where all app contributors are listed;
- the list of licences for the libraries and resources used in the app.

<div style="text-align: center;">
  <img width="310" alt="app information dialog" src="../images/app_info.png" />
  <img width="310" alt="licenses screen" src="../images/licenses.png" />
</div>

## Profile settings

This screen allows you to edit your profile data and configure (to some extent) the discoverability
and visibility of your profile.

From the top bar "⋮" menu, you can also insert a custom emoji into your display name or bio, or open
the external web page to delete your account.

The profile data and preferences which can be edited are:

- display name;
- bio;
- avatar; <a href="#user-profile-experimental-disclaimer">*</a>
- banner; <a href="#user-profile-experimental-disclaimer">*</a>
- custom fields; <a href="#user-profile-experimental-disclaimer">*</a>
- bot (mark account as bot);
- manual approval of follow requests (`locked`);
- make account visible in searches (`discoverable`);
- make following and follower lists private (`hide_collections`);
- exclude your posts from public timelines (`no_index`);
- default **Quote policy** (`Everyone`, `Followers`, or `Nobody`, on Mastodon and compatible
  backends).

<p id="user-profile-experimental-disclaimer">
* depending on the back-end type these fields may not work, e.g. there are some known compatibility
issues on some versions of Friendica
</p>

<div style="text-align: center;">
  <img width="310" alt="edit profile screen" src="../images/edit_profile.png" />
</div>

## Application settings

This screen allows to customize the application appearance and behaviour, it has the following
sections:

- **General**
  - **Language** configures the language for the user interface;
  - **Default timeline type** sets the timeline type used by default in the Timeline screen;
  - **Configure timeline types** lets you add, remove, and reorder the available feed types
    (default feeds, circles, channels, and groups) shown in the Timeline screen;
  - **Default visibility for posts** configures the visibility (`public`, `unlisted`, `private` —
    i.e. only followers — or `direct` — i.e. only mentions; plus local-only options on compatible
    instances) used for posts by default;
  - **Default visibility for replies** configures the visibility used for replies by default;
  - **URL opening mode** configures how URLs will be opened (external browser or custom tabs);
  - **Exclude replies from timeline** determines whether replies are included by default in the
    Timeline screen;
  - **Open groups in forum mode by default** determines whether group accounts are going to be
    opened in forum mode (as opposed to classic mode) by default;
  - **Image loading mode** allows to configure the image loading policy, choosing from the
    following values:
    - **Always** images are loaded automatically no matter the type of network connection;
    - **On demand** images are never loaded unless you manually use the "Load" button;
    - **In WiFi** images are loaded automatically on Wi-Fi networks and on demand on metered
      networks (data saving mode);
  - **Markup for compositing** determines the type of markup syntax used in new posts (plain text —
    i.e. no markup — BBCode — Friendica-specific — HTML or Markdown — Mastodon
    specific);<a href="#markdown-formatting">*</a>
  - **Max post body lines** configures the maximum number of lines for posts which will be shown in
    feeds;
  - **Conversation reply depth** configures how many nesting levels of replies are loaded and
    displayed in conversations;
  - **Translation provider** lets you configure and select a custom **LibreTranslate** server
    (server URL and optional API key) for translating posts;
  - **Notification mode** allows to configure the notification strategy among the following values:
    - **Push** receive end-to-end encrypted push notifications using
      UnifiedPush;<a href="#notifications-unifiedpush">**</a>
    - **Pull** periodically check in background for incoming
      notifications;<a href="#notifications-background-check">***</a>
    - **Disabled** notifications will be fetched at app startup or when refreshing the list;
  - **Push notification state** displays the state of the UnifiedPush integration and notification
    permission (e.g. "Enabled" or "Initializing…"; if more than one distributor is available on the
    device, the "Select distributor" value allows you to open a bottom sheet to pick one);
  - **Check for notifications in background** (if "Pull" strategy selected) configures the time
    interval between background checks for incoming notifications;
- **Look & Feel**
  - **Post layout** choose the layout used for posts in timelines (full, compact, distraction-free,
    card);
  - **UI theme** configures the color theme (system default, light, dark, or dark optimized for
    AMOLED screens);
  - **Font family** configures the font used in the UI;
  - **Font size** configures the scale factor applied to fonts in the UI;
  - **Theme color** allows to choose a color to generate a Material 3 palette from;
  - **Reply bar theme** configures the color palette used for nested reply bars in threads;
  - **Material You** (Android) generate a color palette based on the system wallpaper;
  - **Hide navigation bar while scrolling** determines whether the bottom navigation (and top bar)
    are going to disappear or not while the inner screen content is scrolled;
  - **Application icon** (Android) change the application icon (default or "classic" one);
  - **Status and navigation bar theme** (Android) change the theme of the status bar (top) and of
    the system navigation bar (bottom);
- **NSFW**
  - **Manage filters** opens the ban and [filter management](#filter-management) screen;
  - **Include NSFW contents** enables a client-side filter to exclude sensitive posts;
  - **Blur NSFW media** allows, if sensitive contents are included, to blur images and hide videos
    when they occur in timelines;
- **Debug**
  - **About this app** opens the [app information](#app-information) dialog;
  - **Enable anonymous crash reports** determines whether anonymous crash reports are enabled for
    all accounts (changing this option requires the app to be restarted afterward);
- **Other**
  - **Export settings** export the current settings to a JSON file (which can be imported if you
    change account or clear the app data);
  - **Import settings** import application settings from a JSON file.

<p id="markdown-formatting">
* please choose wisely: <em>Markdown</em> is supported only by some versions of Mastodon (e.g.
glitch-soc), if you do not know what you are doing stick to HTML or plain text, otherwise your posts
may not be formatted correctly!
</p>

<p id="notifications-unifiedpush">
** in order for UnifiedPush to work, a distributor must be installed on your device, e.g.
<a href="https://unifiedpush.org/users/distributors/nextpush/">NextPush</a> and configured with the
corresponding server-side NextPush app where you have, in turn, registered and paired the
remote account you are currently using on your instance
</p>

<p id="notifications-background-check">
*** in order for this to work, the application must not have any restriction for background activity,
so please make sure to check the battery saving restrictions for Raccoon in your system settings
</p>

<div style="text-align: center;">
  <img width="310" alt="settings screen, part 1" src="../images/settings_1.png" />
  <img width="310" alt="settings screen, part 2" src="../images/settings_2.png" />
</div>

## Filter management

This screen allows you to manage and revoke current restrictions on other accounts or keywords. It is
divided into the following four sections:

- **Muted** for muted accounts;
- **Bans** for banned ones;
- **Limited** for users with a rate-limit;
- **Words** for specific filters based on words you choose to exclude from your timeline (you can
  add new stop words from the top bar "⋮" menu).

<div style="text-align: center;">
  <img width="310" alt="manage bans screen" src="../images/manage_bans.png" />
</div>

## Post composer

This screen allows you to create new posts, replies, quotes, or edits. The action menu in the top
app bar contains the following items (depending on the current mode and instance capabilities):

- **Save draft** changes the publishing type from regular or scheduled to draft;
- **Set schedule** / **Update schedule date** changes the publishing type to scheduled or updates
  the scheduled date and time;
- **Publish immediately** switches back from draft or scheduled mode to regular publication;
- **Insert emoji** allows you to insert a custom emoji;
- **Open preview** opens a preview of the post (only if the active markup mode is _not_ plain
  text);
- **Add spoiler**/**Remove spoiler** to add or remove a content warning/spoiler for the post;
- **Add title**/**Remove title** to add or remove a title for the post (Friendica only);
- **Add poll**/**Remove poll** to attach or remove a poll with custom options, multiple-choice
  toggle, and expiration date (Mastodon and derivatives, when no attachments or quoted post are
  present);
- **Insert list** adds an itemized list (only in rich editing modes);
- **Change markup type** to change the markup syntax for rich text editing for the current post;
- **Quote policy** overrides who is allowed to quote this post (`Everyone`, `Followers`, or
  `Nobody`, on compatible backends when not saving as a draft).

Below the top bar there is a header containing:

- an indication of the current user (who will be the author of the post);
- the visibility (`public`, `unlisted`, `private`, `direct`, local-only visibilities on compatible
  instances, or a Friendica circle);
- the schedule date and time (for scheduled posts);
- the current character count / character limit according to instance configuration.

Below the header you can find the main text field for the post body (with autocomplete suggestions
when typing `@` mentions or `#` hashtags), a **Sensitive content (NSFW)** toggle, and any attached
media (with editable alt text), poll editor, or quoted post preview. Before publishing, Raccoon can
also warn you if an attachment is missing alt text or if a reply has wider visibility than the
parent post.

In the bottom part of the screen there is a toolbar with:

- **Add image** to add an image from the device gallery as an attachment (disabled when a poll or
  quote incompatible with attachments is present);
- **Embed image** to insert an image from the device gallery directly in the post body (Friendica
  only);
- formatting buttons (shown only when the markup mode is _not_ plain text):
  - **Add link** to add a hyperlink;
  - **Bold** to insert some text in bold;
  - **Italic** to insert some text in italic;
  - **Underline** to insert some underlined text;
  - **Strikethrough** to insert some text with a strikethrough effect;
  - **Code** to insert monospaced font;
- **Submit** the submit button displaying:
  - a Send icon for regular publication;
  - a Save icon for drafts;
  - a Schedule icon for scheduled posts.


<div style="text-align: center;">
  <img width="310" alt="composer screen" src="../images/composer.png" />
</div>

## Create report

This screen allows to create a report for either a user or a specific post.

It contains a selector to choose the kind of violation among:

- **Spam** the post is spam or user is spamming;
- **Legal** issue the post or user infringes some existing legislation;
- **Rule** (Mastodon-only) the post or user does not follow the instance rules (in this case you
  will have to select which rule is violated);<a href="#report-rule-disclaimer">*</a>
- **Other** any other kind of issue.

Below you can write the report body in a text field and, finally, the "Forward report" switch allows
you to select whether this report should only be delivered to your instance admins or, if you are
reporting a content coming from a federated instance, it should be handled by the admins of the
source instance too.<a href="#report-forward-disclaimer">**</a>

<p id="report-rule-disclaimer">
* on Friendica rule violation are not supported yet and if they are submitted they get rejected by
the server (with a 422 - Unprocessable entity), so this option has been hidden
</p>
<p id="report-forward-disclaimer">
** on Friendica this switch is supported (does not cause a 422 error) but it does not seem to have
any effect
</p>

<div style="text-align: center;">
  <img width="310" alt="create report screen" src="../images/report.png" />
</div>

## User feedback

This form allows you to submit your feedback to the developers (e.g. to report a bug or suggest some
improvements).

Apart from writing your comment, you can optionally specify an email address (e.g. if
you wish to be contacted for clarifications).

This is just a utility screen for those who prefer not to use the issue tracker on GitHub (e.g.
because they do not have an account).

Warning: this only works if you have activated the "Enable anonymous crash reports" option in
the [settings](#application-settings) screen.

<div style="text-align: center;">
  <img width="310" alt="submit user feedback screen" src="../images/user_feedback.png" />
</div>

## Circles

This screen contains all the custom feeds that can be used in the timeline, which comprise:

- user-defined lists (like Mastodon lists or
  Friendica [circles](https://wiki.friendi.ca/docs/groups-and-privacy));
- Friendica [channels](https://wiki.friendi.ca/docs/channel);
- one item for each group among the accounts you follow.

> The reason why all these heterogeneous elements are in the same list is because they are all
> returned by the same API for compatibility with Mastodon clients.

To make it easier to browse and understand this list, Raccoon divides the list in sections, each
with its header specifying the type of the following items.

Among these three categories, the only one which allow to be modified is the first one, for which
you can use the "⋮" button to:

- edit the circle name;
- delete the circle;
- see the circle members and add new ones (with the "+" button) or remove existing ones.

Please remember that in Friendica by default all non-group contacts are added to the "Friends"
circle and all group contacts are added to "Group". Albeit being created by the system, "Friends"
and "Groups" are regulars circles that can be changed or deleted.

By tapping on each item in the circle list, you will open the corresponding post list, i.e.:

- the [forum mode](#forum-mode) for groups;
- a dedicated timeline, for all other circles.

<div style="text-align: center;">
  <img width="310" alt="circle list screen" src="../images/circles_list.png" />
  <img width="310" alt="circle detail screen" src="../images/circle_detail.png" />
</div>

## Direct messages (Friendica-only)

This section contains the list of private conversations with your contacts. For each
item in the list, you can see:

- the contact avatar, username and display name;
- the title of the conversation (defaulting to the first message);
- some lines of the last message;
- the total number of messages;
- the time elapsed since the last message was received.

Tapping on each item you can open the conversation detail, in the form of a traditional chat with
message bubbles and a text field in the bottom part of the screen to send new ones.

Messages are being downloaded as long as they arrive while you are in this screen, otherwise you
have to manually refresh the conversation list.

<div style="text-align: center;">
  <img width="310" alt="conversation list screen" src="../images/dm_list.png" />
  <img width="310" alt="conversation  detail screen" src="../images/dm_detail.png" />
</div>

## Gallery (Friendica-only)

This screen contains the list of albums in your multimedia gallery. For each album you can either
edit its name, delete it or, tapping on the list item, access the pictures contained in it.

For each picture in an album, you will have the possibility to:

- edit its description;
- delete it from the Gallery;
- move it to another album.

<div style="text-align: center;">
  <img width="310" alt="gallery list screen" src="../images/gallery_list.png" />
  <img width="310" alt="gallery  detail screen" src="../images/gallery_detail.png" />
</div>

## Unpublished items

This screen contains all the items awaiting publication, and it is divided into two sections:

- **Scheduled** i.e. the list scheduled posts;
- **Drafts** i.e. the list of drafts you created;

each item can be deleted or, by tapping on it, opened in edit mode.

**Beware** that on most instances scheduled posts can <u>not</u> be modified except for their
schedule date, so the preferred way to save a post and edit for later is:

- create a post with the "Only mentions" (`direct`) visibility without mentioning any user so that
  it is only visible to you;
- create a draft, keeping in mind that draft are just **local records** saved in the application
  database and are not stored anywhere remotely, so will lose them if you change device or clear the
  application storage of Raccoon.

<div style="text-align: center;">
  <img width="310" alt="unpublished items screen" src="../images/drafts.png" />
</div>

## Calendar (Friendica-only)

This screen shows the event calendar, i.e. the list of events shared with you divided by month with,
for each item:

- event title;
- start date;
- (optional) end date;
- (optional) location.

For each event, you can export it to your device calendar and, by tapping on each list item, access
a detail screen where more details (like a more extended description) are displayed.

<div style="text-align: center;">
  <img width="310" alt="calendar event list screen" src="../images/calendar_list.png" />
  <img width="310" alt="event detail screen" src="../images/calendar_detail.png" />
</div>

## Announcements (Mastodon-only)

This screen contains the list of announcements published by instance admins.

For each item in the list you can see:

- an unread indicator (if the message is new);
- the announcement textual content;
- the list of user reactions;
- the publication date.

Every time you refresh this list, all unread items are marked as read.

You can tap on an existing reaction to increment the counter by 1, or you can use the "+" button to
insert a new reaction (when reactions are enabled for the announcement). If you tap again on your
reaction, you are going to remove it and the counter will therefore be decremented by 1.

<div style="text-align: center;">
  <img width="310" alt="announcements screen" src="../images/announcements.png" />
</div>

## Shortcuts

This screen contains a list of the shortcuts to foreign instances you added from the post or user
drop-down menu. By using the "⋮" button, each item can be removed from the list.

If you tap on an item, the corresponding local timeline will be displayed. This screen looks very
similar to a regular [timeline](#timeline) but, whenever you perform an interaction (e.g. like or
add to bookmarks) the post is "translated" to a reference on your current instance and the action
takes effect on that (this is why operations may take longer).

<div style="text-align: center;">
  <img width="310" alt="shortcut list screen" src="../images/shortcut_list.png" />
  <img width="310" alt="shortcut timeline screen" src="../images/shortcut_detail.png" />
</div>

