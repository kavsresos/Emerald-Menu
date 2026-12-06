# Pay All (Fabric client mod)

Press `K` (rebindable under Controls > Miscellaneous). The mod checks your /bal, asks you to confirm,
and on Yes sends `/pay <player> <balance - 100K>`.

## Before building
1. Edit `RECIPIENT` (and `TAX_BUFFER` if needed) in `src/main/java/com/example/payall/PayAllMod.java`.
2. Check `gradle.properties` against https://fabricmc.net/develop for your Minecraft version
   (minecraft_version, loader_version, loom_version, fabric_api_version).
3. Make sure the `BAL` regex matches the real /bal chat message on Donut SMP.

## Building with GitHub Actions
Push this folder to a GitHub repo. Go to the Actions tab, open the latest run, and download the
`payall-mod` artifact. The jar (not the `-sources` one) goes in your `mods` folder with Fabric API.
