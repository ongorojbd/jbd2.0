/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.items.food;


import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
// unused imports removed
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.D4C;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ReachIncrease;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ToxicImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Triplespeed;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.Holiday;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class Pasty extends Food {

	{
		reset();

		energy = Hunger.STARVING;

		bones = true;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_EAT) && Holiday.getCurrentHoliday() == Holiday.MAY_EVENT && Random.Int(7) == 0) {
			Pasty returned = new Pasty();
			if (!returned.collect()) {
				Dungeon.level.drop(returned, hero.pos).sprite.drop();
			}
			GLog.p(Messages.get(this, "cake_bonus"));
		}
	}

	@Override
	public void reset() {
		super.reset();
		switch(Holiday.getCurrentHoliday()){
			case NONE: default:
				image = ItemSpriteSheet.PASTY;
				break;
			case LUNAR_NEW_YEAR:
				image = ItemSpriteSheet.STEAMED_FISH;
				break;
            case STEEL_BALL_RUN:
                image = ItemSpriteSheet.RAINBOW_POTION;
                break;
			case CHUSEOK:
				image = ItemSpriteSheet.SHATTERED_CAKE;
				break;
		case APRIL_FOOLS:
			image = ItemSpriteSheet.CHOC_AMULET;
			break;
		case MAY_EVENT:
			image = ItemSpriteSheet.VANILLA_CAKE;
			break;
		case EASTER:
				image = ItemSpriteSheet.EASTER_EGG;
				break;
			case HALLOWEEN:
				image = ItemSpriteSheet.PUMPKIN_PIE;
				break;
			case WINTER_HOLIDAYS:
				image = ItemSpriteSheet.CANDY_CANE;
				break;
		}
	}

	@Override
	protected void satisfy(Hero hero) {
		if (Holiday.getCurrentHoliday() == Holiday.LUNAR_NEW_YEAR){
			//main item only clears 300 hunger on lunar new year...
			energy = Hunger.HUNGRY;
		}

		super.satisfy(hero);
	}

	@Override
	protected void onEatFX(Hero hero) {
		switch(Holiday.getCurrentHoliday()){
			default:
				break; //do nothing extra
			case LUNAR_NEW_YEAR:
				//...but it also awards an extra item that restores 150 hunger
				FishLeftover left = new FishLeftover();
				if (!left.collect()){
					Dungeon.level.drop(left, hero.pos).sprite.drop();
				}
				break;
            case STEEL_BALL_RUN:
                //gives 10% of level in exp, min of 2
                int expToGive = Math.max(2, hero.maxExp()/10);
                hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(expToGive), FloatingText.EXPERIENCE);
                hero.earnExp(expToGive, PotionOfExperience.class);
                Sample.INSTANCE.play( Assets.Sounds.LULLABY );
                break;
			case CHUSEOK:
				// 송편: 포만감은 기본과 동일. 추가 효과: 축복 5턴 + 아티팩트 충전 1턴, 작은 치유
				Buff.affect( hero, Bless.class, 5f );
				int heal = Math.max(2, hero.HT/25);
				hero.HP = Math.min(hero.HT, hero.HP + heal);
				hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING );
				break;
			case APRIL_FOOLS:
				Sample.INSTANCE.play(Assets.Sounds.MIMIC);

				switch (Random.Int(8)){
					case 0:
						Buff.affect( hero, Triplespeed.class, 3f );
						break;
					case 1:
						Buff.affect(hero, Swiftthistle.TimeBubble.class).threeTurns();
						break;
					case 2:
						Buff.affect(hero, Poison.class).set(3f);
						break;
					case 3:
						Buff.affect( hero, Hex.class, 3f );
						break;
					case 4:
						Buff.affect(hero, ToxicImbue.class).set(3f);
						break;
					case 5:
						Buff.affect( hero, ReachIncrease.class, 3f );
						break;
					case 6:
						Buff.affect( hero, Vertigo.class, 3f );
						break;
					case 7:
						Buff.affect( hero, Bless.class, 3f );
						break;
				}

				break;
		case EASTER:
			ArtifactRecharge.chargeArtifacts(hero, 2f);
			ScrollOfRecharging.charge( hero );
			break;
			case HALLOWEEN:
				//heals for 5% max hp, min of 3
				int toHeal = Math.max(3, hero.HT/20);
				hero.HP = Math.min(hero.HP + toHeal, hero.HT);
				hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString(toHeal), FloatingText.HEALING );
				break;
			case WINTER_HOLIDAYS:
				ScrollOfRecharging.charge( hero );
				ArtifactRecharge.chargeArtifacts(hero, 1f);
				Buff.affect(hero, D4C.class).oneTurn();
				break;
		}
	}

	@Override
	public String name() {
		switch(Holiday.getCurrentHoliday()){
			case NONE: default:
				return super.name();
			case LUNAR_NEW_YEAR:
				return Messages.get(this, "fish_name");
            case STEEL_BALL_RUN:
                return Messages.get(this, "rainbow_name");
			case CHUSEOK:
				return Messages.get(this, "songpyeon_name");
		case APRIL_FOOLS:
			return Messages.get(this, "amulet_name");
		case MAY_EVENT:
			return Messages.get(this, "cake_name");
		case EASTER:
				return Messages.get(this, "egg_name");
			case HALLOWEEN:
				return Messages.get(this, "pie_name");
			case WINTER_HOLIDAYS:
				return Messages.get(this, "cane_name");
		}
	}

	@Override
	public String desc() {
		switch(Holiday.getCurrentHoliday()){
			case NONE: default:
				return super.desc();
			case LUNAR_NEW_YEAR:
				return Messages.get(this, "fish_desc");
            case STEEL_BALL_RUN:
                return Messages.get(this, "rainbow_desc");
			case CHUSEOK:
				return Messages.get(this, "songpyeon_desc");
		case APRIL_FOOLS:
			return Messages.get(this, "amulet_desc");
		case MAY_EVENT:
			return Messages.get(this, "cake_desc");
		case EASTER:
				return Messages.get(this, "egg_desc");
			case HALLOWEEN:
				return Messages.get(this, "pie_desc");
			case WINTER_HOLIDAYS:
				return Messages.get(this, "cane_desc");
		}
	}

	@Override
	public int value() {
		return 20 * quantity;
	}

	public static class FishLeftover extends Food {

		{
			image = ItemSpriteSheet.FISH_LEFTOVER;
			energy = Hunger.HUNGRY/2;
		}

		@Override
		public int value() {
			return 10 * quantity;
		}
	}
}