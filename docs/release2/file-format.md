## File format

The application stores user data in a JSON file. We use Argon2 to hash the users passwords.
The JSON file is an associative array of user data for different users. The user data of a user (username and password) is associated with the user's username.

Example (`user_data.json`):

```json
{
  "Isak": {
    "username": "Isak",
    "password": "$argon2id$v=19$m=47104,t=1,p=1$3HHAGeJ13wMAKhNs59HG/A$fNByGBM2g/tkV0psVaqLxf8cJknr9lZ7ki5woDczV2w"
  },
  "Øystein": {
    "username": "Øystein",
    "password": "$argon2id$v=19$m=47104,t=1,p=1$4Gp377gWpXOhqnZz9AhzMg$yQoLk8J0xtaAEsg53+M6ypRlUo7BnJptHAmjBaJggNE"
  },
  "jule": {
    "username": "jule",
    "password": "$argon2id$v=19$m=47104,t=1,p=1$wBulHGPw3javnlpgfqRaeA$/ubnjIxtgRzqP3KuHFZuFmJRhFPTjvGOoS5LKIeLTNU"
  }
}