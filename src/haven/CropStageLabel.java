package haven;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;

/*
 * Project: crop stage text.
 *
 * Draws the numerical growth stage over farm crops. Two gob formats exist:
 *
 * 1. "field" gobs (gfx/terobjs/field) -- a 44x44 tilled patch whose embedded
 *    factory (verified by disassembling the res's Code layer) parses its
 *    sprite-data as [int16 crop resource id][uint8 stage byte]. The stage
 *    byte is a FastMesh.MeshRes id of the crop's own resource (e.g. cabbage
 *    ids 0..3 = 4 stages). The crop resource is resolved via the embedded
 *    id through Session.getres().
 *
 * 2. standalone crop gobs (gfx/terobjs/plants/<crop>) -- sprite-data is
 *    just [uint8 stage byte].
 *
 * In both cases the raw mesh id is mapped to a clean 1-based stage number
 * by ranking it among the crop resource's distinct mesh ids, then drawn
 * above the gob in world space.
 *
 * Toggled by the "Crop Stage Text" option in the Cheats tab (Config.cropstage).
 */
public class CropStageLabel extends PView.Draw2D {
    final Gob gob;
    final int stage;
    final float h;
    static final Tex[] texcache = new Tex[256];
    static final Map<String, int[]> idcache = new HashMap<String, int[]>();
    // how far above the gob (in world units) to draw the number
    static final float height = 8.0f;

    CropStageLabel(Gob gob, int stage, float h) {
        this.gob = gob;
        this.stage = stage;
        this.h = h;
    }

    public void draw2d(GOut g) {
        if((gob.sc == null) || (gob.sczu == null))
            return;
        Tex t = gettext(stage);
        if(t == null)
            return;
        Coord sc = gob.sc.add(new Coord(gob.sczu.mul(h)));
        if(sc.isect(Coord.z, g.sz))
            g.aimage(t, sc, 0.5, 1.0);
    }

    static Tex gettext(int stage) {
        if((stage < 1) || (stage >= texcache.length))
            return(null);
        if(texcache[stage] == null) {
            Text txt = Text.render(String.valueOf(stage), Color.WHITE);
            texcache[stage] = new TexI(Utils.outline2(txt.img, Color.BLACK));
        }
        return(texcache[stage]);
    }

    // returns the 1-based stage number to display, or 0 for "draw nothing"
    static int computestage(Resource res, Message sdt) {
        if((sdt == null) || (sdt.blob.length == 0))
            return(0);
        int stagebyte = Utils.ub(sdt.blob[0]);
        int[] ids = getids(res);
        if((ids == null) || (ids.length == 0))
            return(stagebyte);
        for(int i = 0; i < ids.length; i++) {
            if(ids[i] == stagebyte)
                return(i + 1);
        }
        return(stagebyte);
    }

    // sorted distinct mesh ids in [0,255] for the resource (the stage values)
    static int[] getids(Resource res) {
        String name = res.name;
        int[] ids = idcache.get(name);
        if(ids != null)
            return(ids);
        TreeSet<Integer> set = new TreeSet<Integer>();
        try {
            for(FastMesh.MeshRes mesh : res.layers(FastMesh.MeshRes.class)) {
                if((mesh.id >= 0) && (mesh.id <= 255))
                    set.add(Integer.valueOf(mesh.id));
            }
        } catch(Exception e) {
        }
        int[] arr = new int[set.size()];
        int i = 0;
        for(Integer v : set)
            arr[i++] = v.intValue();
        idcache.put(name, arr);
        return(arr);
    }

    // stage for a "field" gob: sdt = [int16 crop resid][uint8 stage byte]
    // (format verified by disassembling field.res's embedded Code layer)
    static int fieldstage(Gob gob, Message sdt) {
        if((sdt == null) || (sdt.blob.length < 3))
            return(0);
        try {
            Message m = sdt.clone();
            int resid = m.int16();
            int stagebyte = m.uint8();
            Resource cropres = null;
            try {
                cropres = gob.glob.sess.getres(resid).get();
            } catch(Throwable e) {
            }
            if(cropres != null) {
                Message sm = new Message(0);
                sm.adduint8(stagebyte);
                return(computestage(cropres, sm));
            }
            // resource not resolvable: crop ids are 0-based contiguous,
            // so byte+1 is the best fallback
            return(stagebyte + 1);
        } catch(Throwable e) {
            return(0);
        }
    }

    // ---- in-game diagnostics: one console line per gob, rate-limited ----
    static final java.util.HashSet<Long> diagged = new java.util.HashSet<Long>();
    static int diagcount = 0;

    static void diag(Gob gob, String name, Sprite spr, Message sdt, int stage, boolean detect) {
        if(diagcount >= 150)
            return;
        if(!diagged.add(Long.valueOf(gob.id)))
            return;
        diagcount++;
        StringBuilder hex = new StringBuilder();
        if(sdt != null) {
            for(int i = 0; i < Math.min(sdt.blob.length, 8); i++)
                hex.append(String.format("%02x", Integer.valueOf(sdt.blob[i] & 0xff)));
        }
        System.out.println("[CROPSTAGE] gob=" + gob.id + " res=" + name +
            " spr=" + (spr == null ? "null" : spr.getClass().getSimpleName()) +
            " sdt=" + hex + " stage=" + stage +
            (detect ? " detect" : " loose") +
            (stage > 0 ? " LABEL" : " nolabel") + " cfg=" + Config.cropstage);
    }
}