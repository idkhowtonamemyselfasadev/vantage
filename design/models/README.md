# The 3D models of the paper look

`art.js` holds one small three.js model per module and per page; `npm install && npm run bake` renders them all to
`mod/src/main/resources/assets/vantage/textures/gui/model`. A new module gets its model here, named after the module in lower case
with `_` for everything that is not a letter or digit ("3D Hand" is `3d_hand`). Without one the menu shows its category's model.
