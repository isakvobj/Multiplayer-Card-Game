# Persistence

There are different ways of approaching persistence in app development.

In our development we have taken a implicit saving approach. There are two main approaches to persistence.

## Document metaphor

System design where users have to manually save their documents or other data, as a parallell to older text editing programs and such, where users have to make sure to save their documents themselves.


## Implicit saving

A design where users data get saved continuously, and without need for their approval. This is common in things like mobile apps, and seemless programs like Google docs.

## Our reasons for using implicit saving

The main advantage of implicit saving is that the user has a way smoother experience in using the app. The user has less to worry about. In addition it makes sure that data is saved at all important times, with less room for user error. This approach works well for games and the like, where the main focus is on the enjoyment and immersion in the game, and not the practical and precise applications of the program. We save implicitly, because it is smoother for the user, and in our case it would not make much sense for a user having to upload their own profile or user to the persistant data.

A disadvantage of implicit saving is that it is harder to undo mistakes. In our case it would be problematic if a user makes a typo in their sign up, and cant find the user, or clogs the persistant data with unnecessary data. To combat this we implementet a confirmation of the users password when they sign up. Such that the only thing the user can enter wrong realisticly is their username, but considering the fact that passwords usually are more complex, that seems less likely. The issue would still be apparent if the user had to upload their user profile, there would still be room for error, but it would be more taxing on the user.

When using implicit saving it can also be less visible to the user what is happening, and what data is being stored. To combat this, we try to make sure to make it transparent to the user what is happening through other means. For example, in our app now, the user can expect that their login information is stored correctly when they click "Sign up" after entering their username and password, and are then transported to the login screen.