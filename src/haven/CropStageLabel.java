package haven;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;

/*
 * Project: crop stage text.
 *
 * Draws the numerical growth stage over farm crops (cabbage, cotton,
 * pumpkin, rye, tobacco). The server encodes a crop's growth stage in the
 * first byte of the gob's sprite-data (sdt) message; that byte is the
 * FastMesh.MeshRes id that the GrowingPlant sprite uses to pick which
 * stage's mesh to render. This maps the raw mesh id to a clean 1-based
 * stage number by ranking it among the resource's distinct mesh ids, then
 * draws it above the crop in world space.
 *
 * Toggled by the "Crop Stage Text" option in the Cheats tab (Config.cropstage).
 */
public class CropStageLabel extends PView.Draw2D {
    final Gob gob;
    final int stage;
    static final Tex[] texcache = new Tex[256];
    static final Map<String, int[]> idcache = new HashMap<String, int[]>();
    // how far above the gob (in world units) to draw the number
    static final float height = 8.0f;

    CropStageLabel(Gob gob, int stage) {
        this.gob = gob;
        this.stage = stage;
    }

    public void draw2d(GOut g) {
        if((gob.sc == null) || (gob.sczu == null))
            return;
        Tex t = gettext(stage);
        if(t == null)
            return;
        Coord sc = gob.sc.add(new Coord(gob.sczu.mul(height)));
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
}