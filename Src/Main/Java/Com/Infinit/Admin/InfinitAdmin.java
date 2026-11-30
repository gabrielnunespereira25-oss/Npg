package com.infinit.admin;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public final class InfinitAdmin extends JavaPlugin implements CommandExecutor, TabCompleter {
    private static final String P = ChatColor.DARK_PURPLE + "[INFINIT ADMIN] " + ChatColor.GRAY;

    @Override public void onEnable() {
        saveDefaultConfig();
        PluginCommand c = getCommand("icadmin");
        if (c == null) { getLogger().severe("icadmin ausente no plugin.yml"); getServer().getPluginManager().disablePlugin(this); return; }
        c.setExecutor(this); c.setTabCompleter(this);
        getLogger().info("THE-INFINIT-ADMIN 1.0.0 ativado.");
    }

    @Override public boolean onCommand(CommandSender s, Command c, String label, String[] a) {
        if (!s.hasPermission("infinitadmin.use")) { s.sendMessage(P + ChatColor.RED + "Sem permissão."); return true; }
        if (a.length == 1 && a[0].equalsIgnoreCase("help")) { help(s); return true; }
        if (a.length != 3 || !List.of("give","take","set").contains(a[0].toLowerCase(Locale.ROOT))) { help(s); return true; }
        String action = a[0].toLowerCase(Locale.ROOT), player = a[1];
        if (!player.matches("[A-Za-z0-9_]{1,16}")) { s.sendMessage(P + ChatColor.RED + "Jogador inválido."); return true; }
        BigDecimal amount;
        try {
            amount = new BigDecimal(a[2]).setScale(2, RoundingMode.UNNECESSARY);
            if (amount.signum() <= 0 || amount.compareTo(new BigDecimal("1000000000")) > 0) throw new NumberFormatException();
        } catch (NumberFormatException | ArithmeticException ex) {
            s.sendMessage(P + ChatColor.RED + "Quantia inválida. Use valor positivo com até 2 casas decimais."); return true;
        }
        String template = getConfig().getString(action + "-command", "").trim();
        if (template.isEmpty()) {
            s.sendMessage(P + ChatColor.RED + "Integração '" + action + "' ainda não foi configurada.");
            s.sendMessage(P + ChatColor.GRAY + "Edite plugins/THE-INFINIT-ADMIN/config.yml.");
            return true;
        }
        String dispatched = template.replace("{player}", player).replace("{amount}", amount.stripTrailingZeros().toPlainString());
        boolean accepted = Bukkit.dispatchCommand(Bukkit.getConsoleSender(), dispatched);
        if (!accepted) { s.sendMessage(P + ChatColor.RED + "O servidor recusou o comando integrado."); return true; }
        s.sendMessage(P + ChatColor.GREEN + "Comando enviado: " + action + " " + player + " " + amount + " IC.");
        getLogger().info(s.getName() + " -> " + dispatched);
        return true;
    }

    private void help(CommandSender s) {
        s.sendMessage(ChatColor.DARK_PURPLE + "===== INFINIT ADMIN =====");
        s.sendMessage(ChatColor.LIGHT_PURPLE + "/icadmin give <jogador> <quantia>");
        s.sendMessage(ChatColor.LIGHT_PURPLE + "/icadmin take <jogador> <quantia>");
        s.sendMessage(ChatColor.LIGHT_PURPLE + "/icadmin set <jogador> <quantia>");
        s.sendMessage(ChatColor.LIGHT_PURPLE + "/icadmin help");
        s.sendMessage(ChatColor.GRAY + "Permissão: infinitadmin.use");
    }

    @Override public List<String> onTabComplete(CommandSender s, Command c, String alias, String[] a) {
        if (a.length == 1) return filter(List.of("give","take","set","help"), a[0]);
        if (a.length == 2 && List.of("give","take","set").contains(a[0].toLowerCase(Locale.ROOT))) {
            List<String> names = new ArrayList<>(); for (Player p : Bukkit.getOnlinePlayers()) names.add(p.getName());
            return filter(names, a[1]);
        }
        return List.of();
    }
    private List<String> filter(List<String> values, String prefix) {
        String p = prefix.toLowerCase(Locale.ROOT);
        return values.stream().filter(v -> v.toLowerCase(Locale.ROOT).startsWith(p)).toList();
    }
}