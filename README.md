# AuraCore

Modern utility plugin for PaperMC 1.21.x servers.

AuraCore started as a personal project to build a cleaner and more polished alternative to the random utility plugins I kept stacking on servers. The goal was simple: keep admin tools lightweight, configurable, and actually pleasant to use without turning the plugin into a bloated mess.

Built for Java 21 and modern Paper servers.


## Features

### Announcements

* Scheduled broadcasts
* MiniMessage support
* Legacy color code support (`&`)
* Hover/click events
* Sound support
* Animated-style announcement formatting
* Per-world support

### Maintenance Mode

* Join blocking
* Staff bypass permission
* Custom maintenance messages
* Command blocking during maintenance
* Chat restrictions

### Player Profiles

* GUI-based profile viewer
* Playtime
* First join / last seen
* Ping/world information
* PlaceholderAPI support

### Staff Notes

* Add/remove/view notes
* SQLite storage
* Staff audit tracking
* Pagination support

### GUI System

* Consistent dark-themed GUI styling
* Reusable inventory framework
* Protected inventory interaction handling

## Requirements

* Java 21
* PaperMC 1.21.x

Optional:

* PlaceholderAPI
* Vault

## Permissions

```text
auracore.admin
auracore.maintenance
auracore.maintenance.bypass
auracore.profile
auracore.notes
auracore.announce
```

## Notes

AuraCore uses SQLite by default and creates its database automatically on startup.

Most messages support:

* MiniMessage
* Legacy `&` color codes

## Developer

Aura Dad (@aura.dad)
[mail@auradad.info](mailto:mail@auradad.info)

## License

MIT License


*Thanks To ChatGPT for this lovely readme.md*
