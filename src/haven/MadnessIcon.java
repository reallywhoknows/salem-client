/*
 *  This file is part of the Haven & Hearth game client.
 *  Copyright (C) 2009 Fredrik Tolf <fredrik@dolda2000.com>, and
 *                     Björn Johannessen <johannessen.bjorn@gmail.com>
 *
 *  Redistribution and/or modification of this file is subject to the
 *  terms of the GNU Lesser General Public License, version 3, as
 *  published by the Free Software Foundation.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  Other parts of this source tree adhere to other copying
 *  rights. Please see the file `COPYING' in the root directory of the
 *  source tree for details.
 *
 *  A copy the GNU Lesser General Public License is distributed along
 *  with the source tree of which this file is a part in the file
 *  `doc/LPGL-3'. If it is missing for any reason, please see the Free
 *  Software Foundation's website at <http://www.fsf.org/>, or write
 *  to the Free Software Foundation, Inc., 59 Temple Place, Suite 330,
 *  Boston, MA 02111-1307 USA
 */

package haven;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Renders the character's madness (insanity) level as a buff-style badge,
 * using the comedy mask artwork from the temper panel
 * (gfx/hud/tempers/bg1..bg10), which decays from an intact mask into a
 * skull as madness rises from 0 to 9.
 *
 * The badge is drawn as the first entry of the Bufflist, so it rests
 * alongside the other buff/debuff icons instead of being anchored to a
 * fixed spot on the HUD. The current level is pushed by the server via
 * the "ins" uimsg and stored here by GameUI. Visibility is controlled by
 * Config.show_madness_icon.
 */
public class MadnessIcon {
    /** Current madness level (0-9); updated by GameUI on each "ins" message. */
    public static int level = 0;

    static final Text.Foundry nfnd = new Text.Foundry("SansSerif", 12);
    static final Tex frame = Resource.loadtex("gfx/hud/buffs/frame");

    static TexI[] masks = null;
    static TexI[] digits = null;

    /** Region of the comedy (right-hand) mask within the 533x78 bg panel. */
    static final int SX = 432, SY = 0, SW = 54, SH = 73;
    /** Offset of the icon art within the frame, and the box the mask fits in. */
    static final int IMGOFF = 6, FIT = 38;

    /** Lazily build (and cache) the scaled comedy-mask icon for a level. */
    static synchronized TexI mask(int lvl) {
        lvl = Utils.clip(lvl, 0, 9);
        if(masks == null) {
            masks = new TexI[10];
            double sc = Math.min((double)FIT / SW, (double)FIT / SH);
            int dw = (int)Math.round(SW * sc), dh = (int)Math.round(SH * sc);
            for(int i = 0; i < 10; i++) {
                try {
                    BufferedImage src = Resource.loadimg("gfx/hud/tempers/bg" + (i + 1));
                    BufferedImage sub = src.getSubimage(SX, SY, SW, SH);
                    BufferedImage dst = new BufferedImage(dw, dh, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g = dst.createGraphics();
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                    g.drawImage(sub, 0, 0, dw, dh, null);
                    g.dispose();
                    masks[i] = new TexI(dst);
                } catch(Loading e) {
                    masks[i] = null;
                }
            }
        }
        return(masks[lvl]);
    }

    /** Lazily build (and cache) the outlined level digit for a level. */
    static synchronized TexI digit(int lvl) {
        lvl = Utils.clip(lvl, 0, 9);
        if(digits == null) {
            digits = new TexI[10];
            for(int i = 0; i < 10; i++)
                digits[i] = new TexI(Utils.outline2(nfnd.render(Integer.toString(i), Color.WHITE).img, Color.BLACK));
        }
        return(digits[lvl]);
    }

    /** Draw the badge (frame + mask + level number) with its top-left at c. */
    public static void draw(GOut g, Coord c) {
        Coord fsz = frame.sz();
        g.image(frame, c);
        TexI m = mask(level);
        if(m != null) {
            Coord msz = m.sz();
            g.image(m, new Coord(c.x + IMGOFF + (fsz.x - 2 * IMGOFF - msz.x) / 2,
                         c.y + IMGOFF + (fsz.y - 2 * IMGOFF - msz.y) / 2));
        }
        TexI d = digit(level);
        g.image(d, new Coord(c.x + fsz.x - d.sz().x - 3, c.y + fsz.y - d.sz().y - 3));
    }

    /** Tooltip for the badge. */
    public static Tex tooltip() {
        return(Text.render(String.format("Madness level: %d", Utils.clip(level, 0, 9))).tex());
    }
}