# Alex's Caves Accurate Mob Spawn

Adjust how many creatures from Alex's Caves appear in the world.

## Configuration

The file is created at `config/alexscavessaccuratemobspawn-common.toml` under `spawn_multipliers`, grouped by cave habitat plus a section for special creatures. Every entry defaults to `1.0` and accepts values from `0.0` to `10.0`.

| Value | Effect |
|---|---|
| `0.0` | The entity is cancelled whenever it would join the world. |
| `0.0 < x < 1.0` | Each join is kept with probability `x`, otherwise cancelled. |
| `1.0` | No change. |
| `x > 1.0` | One entity spawns normally, plus `floor(x) - 1` extra copies and one more with the probability of the fractional part, capped at 50 extra copies per spawn. |

Extra copies are created from the entity type and placed near the original with a random horizontal offset and facing; they do not inherit equipment or other entity data. A re-entrancy guard prevents copied entities from triggering further copies.

## Notes

Because the multiplier reacts to any entity of Alex's Caves joining the world, it covers natural spawning as well as other spawn sources such as spawners, structures, spawn eggs and commands.

---

> ## **Alex's Caves Accurate Mob Spawn**
>
> 🧩 **Prerequisites:** Alex's Caves
>
> 🗂️ **Repository:** [Huziyang520/Alex-s-Caves-Mobs-Accurate-Mob-Spawn](https://github.com/Huziyang520/Alex-s-Caves-Mobs-Accurate-Mob-Spawn)
>
> 🐛 **Issues:** [GitHub Issues](https://github.com/Huziyang520/Alex-s-Caves-Mobs-Accurate-Mob-Spawn/issues)
>
> 💬 **Backup feedback:** [issue.mengcai.online](https://issue.mengcai.online/)
>
> 📜 **License:** GPL-3.0-only
>
> 👤 **Author:** Huziyang520
