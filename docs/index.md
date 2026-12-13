# Raccoon for Friendica

![Raccoon for Mastodon & Friendica](assets/cover.png)

## Overview

Raccoon is a multiplatform client for [Friendica](https://friendi.ca){ target=_blank } and
[Mastodon](https://joinmastodon.org){ target=_blank }.

The app is powered by Kotlin Multiplatform (KMP) and Compose Multiplatform (CMP) and is currently
available for Android and Debian-based GNU/Linux distributions. In the future – who knows? – new
platforms could be added (e.g. iOS).

Like the "twin" Lemmy app, this project started out as an exercise to experiment with KMP and CMP,
push them to the limit with real-world tasks with a fair amount of complexity (image loading,
HTML rendering, file system and gallery access, networking, local database management,
shared preferences, navigation, resource access e.g. fonts/drawables/localization, etc.). But it
quickly grew into a fully functional app that can benefit other users too; this is the reason why it
is released as an open-source app.

## Rationale

Friendica is an _extremely powerful_ and _feature-complete_ platform; it has some distinctive
features that other widespread Fediverse platforms do not have yet (e.g. **groups**, **direct
messages**, **media gallery**, the possibility to organize contacts in **circles** to
read/publish contents, an integrated **event calendar**, etc.), so it deserves to really stand out
in the Fediverse.

Unfortunately, using the web app on a mobile device is not entirely optimal (because the web UI is
very "dense" with information that hardly fits on a mobile screen), and there is no mobile
application that supports all of its features in a user-friendly way:

- most Fediverse apps (e.g. [Moshidon](https://github.com/LucasGGamerM/moshidon){ target=_blank })
  revolve around Mastodon, so they support Friendica only in that subset of features that it shares
  with Mastodon;
- some Friendica-specific apps like [Dica](https://github.com/jasoncheng/dica){ target=_blank }
  or [Friendiqa](https://git.friendi.ca/lubuwest/Friendiqa){ target=_blank } are quite old and
  unmaintained;
- [Relatica](https://gitlab.com/mysocialportal/relatica){ target=_blank } looks very promising, it
  is modern and well maintained and it has received some visibility from important international
  foundations, but it is written using a programming language I don't know so I could not contribute
  to it in any way.

Raccoon tries to combine the feature-completeness of Relatica with the well-polished UI of Moshidon,
providing a Friendica user with everything they need from their device (more complex features such
as content moderation for admins will only be possible via the web app) and presented in a familiar
way like most social clients.

## Key features

Here is a list of the most important features of the app:

- adaptive Material 3 UI supporting compact mobile screens as well as larger tablet and desktop
  windows (with a permanent collapsible navigation drawer and two-pane list-detail layouts);
- timeline view with customizable feed types (local, public, subscriptions, user-defined lists,
  channels, and groups);
- post detail, i.e. opening a conversation in its context to see replies, quotation counts, and the
  list of users who re-shared or favorited it;
- user detail with ability to see posts, posts and replies, pinned posts and media, subscribe for
  notifications from a user, follow/send a request or unfollow them, manage their circle membership,
  and see all following/followers of a given user (with export support for your own lists);
- support for ActivityPub groups (i.e. distribution lists) with a dedicated forum-like (or
  Lemmy-like) mode;
- explore trending posts, hashtags, links, and follow recommendations — on your home instance or on
  a foreign instance — plus shortcuts to browse foreign instances' local timelines;
- follow/unfollow a hashtag and view all the posts containing a given hashtag;
- post actions (re-share, favorite, dislike on Friendica, bookmark, quote/cross-post, open in
  browser, translate via the instance or a custom LibreTranslate server) and – for your own posts –
  edit, delete, or pin to profile;
- global search for hashtags, posts, users, and groups containing specific terms;
- customize the application appearance with post layouts, color themes, Material You, reply bar
  themes, font families, font sizes, etc.;
- login using OAuth2 (or, on Friendica, legacy login with username and password);
- view and edit your own profile data and preferences, including quote policies on compatible
  backends (avatar, banner, and custom fields support depends on the backend);
- view incoming notifications (including quotes and quote updates), filter by type, and receive
  end-to-end encrypted push notifications via UnifiedPush or periodic background checks;
- manage your follow requests and accept/reject each one of them;
- view the list of your favorites, bookmarks, and followed hashtags;
- create posts, replies, and quotes with image attachments (and alt text), a spoiler, a title
  (Friendica), mentions/hashtags autocomplete, quote policy overrides, and rich text formatting in
  HTML, BBCode (Friendica), or Markdown (compatible Mastodon instances);
- create and vote in polls on Mastodon and compatible derivatives (polls on Friendica are displayed
  in read-only mode since voting is not yet supported by the Friendica API);
- schedule a post for a future date or save it to local drafts;
- report posts/users to administrators for content moderation;
- mute/unmute, block/unblock, or rate-limit users and manage muted/blocked/limited accounts as well
  as word filters;
- manage your circles (user-defined lists), which on Friendica can also be used as a publishing
  target;
- multi-account with easy ability to switch between accounts (and, in anonymous mode, to switch
  instance);
- view and react to instance announcements (Mastodon);
- send direct messages (Friendica) to other users and browse private conversations;
- manage your photo gallery and albums (Friendica);
- view your event calendar (Friendica) in read-only mode and export events to your device calendar
  (creating events is not supported by the backend yet).

## Acknowledgements

A special thanks goes to all those who contributed so far:

- [AkesiSeli](https://github.com/AkesiSeli){ target=_blank }
- [informapirata](https://poliverso.org/profile/informapirata){ target=_blank }
- [N7-X](https://github.com/N7-X){ target=_blank }
- [pvagner](https://github.com/pvagner){ target=_blank }
- [toas-koas](https://github.com/toas-koas){ target=_blank }
- [gnu-ewm](https://hosted.weblate.org/user/gnu-ewm){ target=_blank }
- [ktlinux](https://hosted.weblate.org/user/ktlinux){ target=_blank }
- [FitikWasTaken](https://github.com/FitikWasTaken){ target=_blank }
- [தமிழ் நேரம் (TamilNeram)](https://github.com/TamilNeram){ target=_blank }
- [Ricky Tigg](https://hosted.weblate.org/user/tigg){ target=_blank }
- [gregscoor](https://github.com/gregscoor){ target=_blank }
- [guland2000](https://hosted.weblate.org/user/guland2000){ target=_blank }
- [Frederico Gonçalves Guimarães](https://hosted.weblate.org/user/fgguimaraes){ target=_blank }
- [Priit Jõerüüt](https://hosted.weblate.org/user/jrthwlate){ target=_blank }
- all those who reported feedback and ideas through Friendica, Mastodon, GitHub, emails,
  private messages, homing pigeons and every possibly imaginable medium.

This project wouldn't be what it is if it were not for the huge amount of patience and dedication of
these early adopters who sent me continuous feedback and ideas for improvement after every release,
reported bugs, offered to help, submitted translations in their local language, offered help to
other users and made the community a better place, etc.

You are **awesome**… THANKS ❤️🦝️❤️

## Further reading

If what you've read so far sounds interesting and you want to know more, here are some useful links:

- check out the [User manual](manual/en/index.md);
- visit our [Blog](https://livefasteattrashraccoon.github.io/blog){ target=_blank };
- have a look at the
  [README](https://github.com/LiveFastEatTrashRaccoon/RaccoonForFriendica/blob/master/README.md){ target=_blank }
  and [CONTRIBUTING](https://github.com/LiveFastEatTrashRaccoon/RaccoonForFriendica/blob/master/CONTRIBUTING.md){ target=_blank };

If, on the other hand, you just want to interact with the community, provide suggestions, report
bugs, contribute with translations or share your opinion, you can:

- use the [Friendica group](https://poliverso.org/profile/raccoonforfriendicaapp){ target=_blank }
  to receive updates about the new releases, participate in public discussions, share your
  feedback or suggestions;
- join our [Matrix room](https://matrix.to/#/#raccoonforfriendicaapp:matrix.org){ target=_blank }
  to reach out to the developers or other users;
- use the GitHub
  [issue tracker](https://github.com/LiveFastEatTrashRaccoon/RaccoonForFriendica/issues){ target=_blank }
  to report bugs or request features;
- finally, if none of the above methods fits your needs you can write an
  [email](mailto:livefast.eattrash.raccoon@gmail.com).

*[CMP]: Compose Multiplatform
*[KMP]: Kotlin Multiplatform
*[HTML]: Hypertext Markup Language
*[UI]: User Interface
