package com.example.opweapons;

import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;
import java.util.HashMap;
import java.util.UUID;

public class OPWeaponsPlugin extends JavaPlugin implements Listener, CommandExecutor {

    private NamespacedKey weaponKey;
    private NamespacedKey projectileKey;
    private NamespacedKey godRecipeKey;
    private final HashMap<UUID, Long> teleportCooldowns = new HashMap<>();

    @Override
    public void onEnable() {
        weaponKey = new NamespacedKey(this, "op_weapon");
        projectileKey = new NamespacedKey(this, "op_projectile");
        godRecipeKey = new NamespacedKey(this, "god_weapon_recipe");

        getServer().getPluginManager().registerEvents(this, this);
        if (getCommand("opweapon") != null) {
            getCommand("opweapon").setExecutor(this);
        }

        registerGodWeaponRecipe();
        getLogger().info("OPWeapons Plugin v1.2 enabled!");
    }

    private void registerGodWeaponRecipe() {
    ShapedRecipe recipe = new ShapedRecipe(godRecipeKey, createGodWeapon());
    recipe.shape(
            "NSB",
            "VNT",
            "FNN"
    );
    recipe.setIngredient('N', Material.NETHER_STAR);
    recipe.setIngredient('S', Material.NETHERITE_SWORD);
    recipe.setIngredient('B', Material.BOW);
    recipe.setIngredient('V', Material.NETHERITE_AXE);
    recipe.setIngredient('T', Material.BLAZE_ROD);
    recipe.setIngredient('F', Material.TRIDENT);

    Bukkit.removeRecipe(godRecipeKey);
    Bukkit.addRecipe(recipe);
    }

    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        if (!(event.getRecipe() instanceof ShapedRecipe shaped)) return;
        if (!shaped.getKey().equals(godRecipeKey)) return;

        CraftingInventory inv = event.getInventory();
        ItemStack[] matrix = inv.getMatrix();
        if (matrix.length < 9) {
            inv.setResult(null);
            return;
        }

        boolean valid =
                isMaterial(matrix[0], Material.NETHER_STAR) &&
                isOpWeapon(matrix[1], "thunder_sword") &&
                isOpWeapon(matrix[2], "explosive_bow") &&
                isOpWeapon(matrix[3], "vampire_axe") &&
                isMaterial(matrix[4], Material.NETHER_STAR) &&
                isOpWeapon(matrix[5], "teleport_rod") &&
                isOpWeapon(matrix[6], "freeze_trident") &&
                isMaterial(matrix[7], Material.NETHER_STAR) &&
                isMaterial(matrix[8], Material.NETHER_STAR);

        inv.setResult(valid ? createGodWeapon() : null);
    }

    private boolean isMaterial(ItemStack item, Material mat) {
        return item != null && item.getType() == mat;
    }

    private boolean isOpWeapon(ItemStack item, String expectedType) {
        if (item == null || !item.hasItemMeta()) return false;
        String type = item.getItemMeta().getPersistentDataContainer().get(weaponKey, PersistentDataType.STRING);
        return expectedType.equals(type);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Yeh command sirf players use kar sakte hain!");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.YELLOW + "Use karein: /opweapon <thunder|bow|vampire|teleport|freeze|god>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "thunder" -> {
                player.getInventory().addItem(createThunderSword());
                player.sendMessage(ChatColor.AQUA + "Thunder Sword mil gayi!");
            }
            case "bow" -> {
                player.getInventory().addItem(createExplosiveBow());
                player.sendMessage(ChatColor.RED + "Explosive Bow mil gaya!");
            }
            case "vampire" -> {
                player.getInventory().addItem(createVampireAxe());
                player.sendMessage(ChatColor.DARK_RED + "Vampire Axe mil gayi!");
            }
            case "teleport" -> {
                player.getInventory().addItem(createTeleportRod());
                player.sendMessage(ChatColor.LIGHT_PURPLE + "Teleportation Rod mil gayi!");
            }
            case "freeze" -> {
                player.getInventory().addItem(createFreezeTrident());
                player.sendMessage(ChatColor.BLUE + "Freeze Trident mil gaya!");
            }
            case "god" -> {
                player.getInventory().addItem(createGodWeapon());
                player.sendMessage(ChatColor.GOLD + "God Weapon mil gaya!");
            }
            default -> player.sendMessage(ChatColor.RED + "Options: thunder, bow, vampire, teleport, freeze, god");
        }
        return true;
    }

    private ItemStack createGodWeapon() {
        ItemStack god = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = god.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "" + ChatColor.BOLD + "GOD WEAPON");
        meta.setLore(Arrays.asList(
                ChatColor.YELLOW + "Sabhi 5 OP Weapons se bana hua.",
                ChatColor.RED + "Shift + Hit: Target player ko BAN karta hai."
        ));
        meta.addEnchant(Enchantment.SHARPNESS, 20, true);
        meta.addEnchant(Enchantment.UNBREAKING, 10, true);
        meta.addEnchant(Enchantment.LOOTING, 5, true);
        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
        meta.getPersistentDataContainer().set(weaponKey, PersistentDataType.STRING, "god_weapon");
        meta.setCustomModelData(1006);
        god.setItemMeta(meta);
        return god;
    }

    private ItemStack createThunderSword() {
        ItemStack sword = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = sword.getItemMeta();
        meta.setDisplayName(ChatColor.AQUA + "" + ChatColor.BOLD + "Thunder Sword");
        meta.setLore(Arrays.asList(ChatColor.GRAY + "Hit par lightning strike."));
        meta.addEnchant(Enchantment.SHARPNESS, 10, true);
        meta.addEnchant(Enchantment.UNBREAKING, 5, true);
        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
        meta.getPersistentDataContainer().set(weaponKey, PersistentDataType.STRING, "thunder_sword");
        meta.setCustomModelData(1001);
        sword.setItemMeta(meta);
        return sword;
    }

    private ItemStack createExplosiveBow() {
        ItemStack bow = new ItemStack(Material.BOW);
        ItemMeta meta = bow.getItemMeta();
        meta.setDisplayName(ChatColor.RED + "" + ChatColor.BOLD + "Explosive Bow");
        meta.setLore(Arrays.asList(ChatColor.GRAY + "Arrow hit par explosion."));
        meta.addEnchant(Enchantment.POWER, 10, true);
        meta.addEnchant(Enchantment.INFINITY, 1, true);
        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
        meta.getPersistentDataContainer().set(weaponKey, PersistentDataType.STRING, "explosive_bow");
        meta.setCustomModelData(1002);
        bow.setItemMeta(meta);
        return bow;
    }

    private ItemStack createVampireAxe() {
        ItemStack axe = new ItemStack(Material.NETHERITE_AXE);
        ItemMeta meta = axe.getItemMeta();
        meta.setDisplayName(ChatColor.DARK_RED + "" + ChatColor.BOLD + "Vampire Axe");
        meta.setLore(Arrays.asList(ChatColor.GRAY + "50% damage life steal."));
        meta.addEnchant(Enchantment.SHARPNESS, 8, true);
        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
        meta.getPersistentDataContainer().set(weaponKey, PersistentDataType.STRING, "vampire_axe");
        meta.setCustomModelData(1003);
        axe.setItemMeta(meta);
        return axe;
    }

    private ItemStack createTeleportRod() {
        ItemStack rod = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = rod.getItemMeta();
        meta.setDisplayName(ChatColor.LIGHT_PURPLE + "" + ChatColor.BOLD + "Teleportation Rod");
        meta.setLore(Arrays.asList(ChatColor.GRAY + "Right-click se 10 blocks teleport."));
        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(weaponKey, PersistentDataType.STRING, "teleport_rod");
        meta.setCustomModelData(1004);
        rod.setItemMeta(meta);
        return rod;
    }

    private ItemStack createFreezeTrident() {
        ItemStack trident = new ItemStack(Material.TRIDENT);
        ItemMeta meta = trident.getItemMeta();
        meta.setDisplayName(ChatColor.BLUE + "" + ChatColor.BOLD + "Freeze Trident");
        meta.setLore(Arrays.asList(ChatColor.GRAY + "Hit ya throw par 5s freeze."));
        meta.addEnchant(Enchantment.LOYALTY, 3, true);
        meta.addEnchant(Enchantment.IMPALING, 5, true);
        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
        meta.getPersistentDataContainer().set(weaponKey, PersistentDataType.STRING, "freeze_trident");
        meta.setCustomModelData(1005);
        trident.setItemMeta(meta);
        return trident;
    }

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        Projectile proj = event.getEntity();
        if (!(proj.getShooter() instanceof Player player)) return;

        ItemStack hand = player.getInventory().getItemInMainHand();
        if (!hand.hasItemMeta()) return;

        String weaponType = hand.getItemMeta().getPersistentDataContainer().get(weaponKey, PersistentDataType.STRING);
        if (weaponType == null) return;

        if (proj instanceof Arrow && "explosive_bow".equals(weaponType)) {
            proj.getPersistentDataContainer().set(projectileKey, PersistentDataType.STRING, "explosive_arrow");
        } else if (proj instanceof Trident && "freeze_trident".equals(weaponType)) {
            proj.getPersistentDataContainer().set(projectileKey, PersistentDataType.STRING, "freeze_trident");
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        if (!item.hasItemMeta()) return;

        String weaponType = item.getItemMeta().getPersistentDataContainer().get(weaponKey, PersistentDataType.STRING);
        if (weaponType == null) return;

        Entity victim = event.getEntity();

        switch (weaponType) {
            case "god_weapon" -> {
                victim.getWorld().strikeLightning(victim.getLocation());
                if (victim instanceof Player target) {
                    if (!player.isSneaking()) return;
                    if (target.hasPermission("opweapons.ban.bypass") || target.isOp()) {
                        player.sendMessage(ChatColor.RED + target.getName() + " ko ban nahi kiya ja sakta (bypass/OP).");
                        return;
                    }
                    event.setCancelled(true);
                    String reason = "Banned by " + player.getName() + " using the God Weapon.";
                    Bukkit.getBanList(BanList.Type.NAME).addBan(target.getName(), reason, null, player.getName());
                    target.kickPlayer(ChatColor.DARK_RED + "You have been banned by the God Weapon!");
                    Bukkit.broadcastMessage(ChatColor.GOLD + "" + ChatColor.BOLD + target.getName() + " was banned by " + player.getName() + "'s God Weapon!");
                }
            }
            case "thunder_sword" -> victim.getWorld().strikeLightning(victim.getLocation());
            case "vampire_axe" -> {
                if (victim instanceof LivingEntity) {
                    AttributeInstance maxHealthAttr = player.getAttribute(Attribute.MAX_HEALTH);
                    double maxHealth = maxHealthAttr != null ? maxHealthAttr.getValue() : 20.0;
                    double heal = event.getFinalDamage() * 0.5;
                    player.setHealth(Math.min(maxHealth, player.getHealth() + heal));
                }
            }
            case "freeze_trident" -> {
                if (victim instanceof LivingEntity living) {
                    freezeEntity(living);
                }
            }
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile proj = event.getEntity();
        String type = proj.getPersistentDataContainer().get(projectileKey, PersistentDataType.STRING);
        if (type == null) return;

        if ("explosive_arrow".equals(type) && proj instanceof Arrow) {
            Location hitLoc = proj.getLocation();
            hitLoc.getWorld().createExplosion(hitLoc, 4.0F, false, false);
            proj.remove();
        } else if ("freeze_trident".equals(type) && event.getHitEntity() instanceof LivingEntity living) {
            freezeEntity(living);
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;

        String weaponType = item.getItemMeta().getPersistentDataContainer().get(weaponKey, PersistentDataType.STRING);
        if (!"teleport_rod".equals(weaponType)) return;

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();
        if (teleportCooldowns.containsKey(uuid) && now - teleportCooldowns.get(uuid) < 2000L) {
            player.sendMessage(ChatColor.RED + "Cooldown active (2s).");
            return;
        }

        Location eye = player.getEyeLocation();
        Location target = eye.clone().add(eye.getDirection().multiply(10));
        target.setYaw(player.getLocation().getYaw());
        target.setPitch(player.getLocation().getPitch());

        if (target.getBlock().getType().isSolid()) {
            target.setY(target.getWorld().getHighestBlockYAt(target) + 1.0);
        }

        player.teleport(target);
        player.getWorld().playSound(target, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.0F);
        player.getWorld().spawnParticle(Particle.PORTAL, target, 30, 0.5, 1.0, 0.5);
        teleportCooldowns.put(uuid, now);
    }

    private void freezeEntity(LivingEntity entity) {
        entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 10));
        entity.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 100, 5));
        entity.setFreezeTicks(140);
        entity.getWorld().spawnParticle(Particle.SNOWFLAKE, entity.getLocation().add(0, 1, 0), 25, 0.5, 0.5, 0.5);
        entity.getWorld().playSound(entity.getLocation(), Sound.BLOCK_GLASS_BREAK, 1.0F, 1.5F);
    }
}
