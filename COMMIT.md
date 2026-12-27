fix(list): match loading rows to the size of the list

- The loading screen shows as many rows as the tab had last time (at least 1, at most 8) instead of always 8
- Sizes are saved per tab and removed on logout
