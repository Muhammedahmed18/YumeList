feat(ui): add a predictive back animation between screens

- Swiping back shrinks the screen and moves it with the finger, over the
  previous screen under a scrim, like Android's own back-to-home
- Completing the swipe drops and fades the screen; cancelling grows it back
- A new swipe takes over from a running animation without a jump
- The back arrow and the back button keep the card transition
