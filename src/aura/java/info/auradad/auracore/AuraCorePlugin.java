package info.auradad.auracore;

import info.auradad.auracore.command.AnnounceCommand;
import info.auradad.auracore.command.AuraCommand;
import info.auradad.auracore.command.NoteCommand;
import info.auradad.auracore.command.ProfileCommand;
import info.auradad.auracore.config.FileStore;
import info.auradad.auracore.data.Database;
import info.auradad.auracore.data.NotesRepository;
import info.auradad.auracore.data.ProfileRepository;
import info.auradad.auracore.gui.MenuListener;
import info.auradad.auracore.listener.SessionListener;
import info.auradad.auracore.listener.MaintenanceListener;
import info.auradad.auracore.service.AnnouncerService;
import info.auradad.auracore.service.MaintenanceService;
import info.auradad.auracore.util.Msg;
import info.auradad.auracore.web.WebhookNotifier;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class AuraCorePlugin extends JavaPlugin {
    private FileStore files;
    private Database database;
    private ProfileRepository profiles;
    private NotesRepository notes;
    private AnnouncerService announcers;
    private MaintenanceService maintenance;
    private Msg msg;
    private WebhookNotifier webhook;

    @Override
    public void onEnable() {
        this.files = new FileStore(this);
        files.loadAll();
        this.msg = new Msg(this);
        this.database = new Database(this);
        database.open();
        database.createTables();
        this.profiles = new ProfileRepository(database);
        this.notes = new NotesRepository(database);
        this.maintenance = new MaintenanceService(this);
        this.announcers = new AnnouncerService(this);
        this.webhook = new WebhookNotifier(this);

        getServer().getPluginManager().registerEvents(new MenuListener(), this);
        getServer().getPluginManager().registerEvents(new SessionListener(profiles), this);
        getServer().getPluginManager().registerEvents(new MaintenanceListener(this, maintenance), this);

        bind("auracore", new AuraCommand(this));
        bind("profile", new ProfileCommand(this));
        bind("note", new NoteCommand(this));
        bind("announce", new AnnounceCommand(this));
        announcers.start();
    }

    @Override
    public void onDisable() {
        if (announcers != null) announcers.stop();
        if (database != null) database.close();
    }

    public void reloadAuraCore() {
        files.loadAll();
        msg.reload();
        maintenance.reload();
        announcers.restart();
    }

    private void bind(String name, org.bukkit.command.CommandExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command == null) throw new IllegalStateException("Missing command in plugin.yml: " + name);
        command.setExecutor(executor);
        if (executor instanceof org.bukkit.command.TabCompleter completer) command.setTabCompleter(completer);
    }

    public FileStore files() { return files; }
    public Database database() { return database; }
    public ProfileRepository profiles() { return profiles; }
    public NotesRepository notes() { return notes; }
    public AnnouncerService announcers() { return announcers; }
    public MaintenanceService maintenance() { return maintenance; }
    public Msg msg() { return msg; }
    public WebhookNotifier webhook() { return webhook; }
}
