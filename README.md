<img src="./ProfileCached.jpg" alt="Logo" align="right" width="150">

ProfileCached
====

Cache online player profiles to reduce requests to the authentication server.

## Note

1. This mod is only available on servers.
2. The server must have "Online Mode" enabled.
3. This mod is NOT intended for servers using "offline mode" and unofficial authentication endpoints (Allow servers to use the unofficial Yggdrasil API **Mod** or **Agent**)
4. This mod does not work when you use a Proxy in front of your server (connecting multiple servers, like BungeeCord and Velocity).

## What gets cached?

The server caches signed profile lookups by UUID. It also reuses a successful login check
when the same player and session are checked again. A new connection needs a new
verification from Mojang, including during an outage. Cached profile data cannot authorize a login.

In `ProfileCached.yml`, `result-timeout` sets the lifetime in minutes (default 1440, minimum 10).
When `verify-last-ip` is enabled, a session cache hit also requires a matching IP address.
If the server does not supply an address, the login check runs normally.

Reloading the configuration clears both caches. The size command counts distinct players.

## Command
- `/pfc reload`
- `/pfc clean <playername>`
- `/pfc cleanall`
- `/pfc size`

**All commands require administrator permission.**

## Download 

- [Modrinth](https://modrinth.com/mod/profile-cached)
- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/profile-cached)

## License
The ProfileCached mod is released under the terms of the GNU General Public License version 3 (GPL-3). This means that you are free to use, modify, and redistribute the mod subject to the conditions set forth by this license.

**No Warranty**  
This software is provided "as is", without any warranty of any kind, either expressed or implied, including but not limited to the implied warranties of merchantability and fitness for a particular purpose. In no event shall the authors or copyright holders be liable for any claim, damages, or other liability arising from its use.

For the full details of your rights and obligations under the GPL-3 license, please refer to the complete license text.
