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
 *  Software Foundation's website at <http://www.fsf.org/>, or write to
 *  the Free Software Foundation, Inc., 59 Temple Place, Suite 330,
 *  Boston, MA 02111-1307 USA
 */

package haven;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;

/**
 * A buff-style HUD badge that displays the character's current madness
 * (insanity) level. The level is pushed by the server via the "ins"
 * uimsg and updated from GameUI -- the same source that drives the
 * temper panel.
 *
 * Styled like a buff/debuff icon: a framed badge containing a spiral
 * "madness" glyph tinted from safe green (level 0) to dangerous red
 * (level 9), the numeric level overlaid in the corner, and a tooltip
 * showing the exact value. Toggled by Config.show_madness_icon.
 */
public class MadnessIcon extends Widget {
    static final Tex frame = Resource.loadtex("gfx/hud/buffs/frame");
    static final Coord imgoff = new Coord(6, 6);
    static final Text.Foundry nfnd = new Text.Foundry("SansSerif", 10);

    int level = 0;
    private final Tex[] glyphs = new Tex[10];
    private Tex ntext = null;

    public MadnessIcon(Coord c, Widget parent) {
        super(c, frame.sz(), parent);
    }

    /** Tint for a given madness level: safe green (0) -> dangerous red (9). */
    static Color levelcolor(int lvl) {
        float f = Utils.clip(lvl, 0, 9) / 9.0f;
        return(new Color(Utils.clip((int)(110 + f * 145), 0, 255),
                 Utils.clip((int)(205 * (1 - f)), 0, 255),
                 Utils.clip((int)(70 * (1 - f)) + 25, 0, 255)));
    }

    /** Lazily build (and cache) the spiral glyph for a level. */
    private Tex glyph(int lvl) {
        if(glyphs[lvl] != null)
            return(glyphs[lvl]);
        Coord isz = frame.sz().sub(imgoff.add(imgoff));
        int s = Math.min(isz.x, isz.y);
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setColor(new Color(0, 0, 0, 170));
        g.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        spiral(g, s);
        g.setColor(levelcolor(lvl));
        g.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        spiral(g, s);
        g.dispose();
        glyphs[lvl] = new TexI(img);
        return(glyphs[lvl]);
    }

    private static void spiral(Graphics2D g, int s) {
        double cx = s / 2.0, cy = s / 2.0, maxr = s / 2.0 - 3.5, turns = 2.6;
        Path2D p = new Path2D.Double();
        int steps = 120;
        for(int i = 0; i <= steps; i++) {
            double t = (double)i / steps;
            double ang = t * turns * 2 * Math.PI;
            double r = t * maxr;
            double x = cx + r * Math.cos(ang), y = cy + r * Math.sin(ang);
            if(i == 0)
                p.moveTo(x, y);
            else
                p.lineTo(x, y);
        }
        g.draw(p);
    }

    /** Called from GameUI on each "ins" server message. */
    public void update(int n) {
        n = Utils.clip(n, 0, 99);
        if(n != level) {
            level = n;
            ntext = null;
        }
    }

    public void draw(GOut g) {
        g.image(frame, Coord.z);
        Tex gt = glyph(Utils.clip(level, 0, 9));
        g.image(gt, imgoff.add(frame.sz().sub(imgoff.add(imgoff)).sub(gt.sz()).div(2)));
        if(ntext == null)
            ntext = new TexI(Utils.outline2(nfnd.render(Integer.toString(level), Color.WHITE).img, Color.BLACK));
        g.image(ntext, sz.sub(ntext.sz()).sub(3, 3));
    }

    public Object tooltip(Coord c, Widget prev) {
        if(c.isect(Coord.z, sz))
            return(RichText.render(String.format("Madness level: %d", level), 0).tex());
        return(null);
    }
}