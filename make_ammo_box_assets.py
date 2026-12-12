from PIL import Image, ImageDraw
from pathlib import Path
import json

ROOT = Path('/mnt/data/upgrade-work/neoforge/src/main/resources/assets/more_easier_tacz')
TEX_DIR = ROOT / 'textures/item'
MODEL_DIR = ROOT / 'models/item'
TEX_DIR.mkdir(parents=True, exist_ok=True)
MODEL_DIR.mkdir(parents=True, exist_ok=True)

# The 128x128 atlas contains individual faces for the 3D model.
# UVs in the item model map each 2x-pixel-art face region to its cuboid face.
def make_atlas(kind: str):
    im = Image.new('RGBA', (128,128), (0,0,0,0))
    d = ImageDraw.Draw(im)
    if kind == 'spatial':
        c = {
            'outer': (18,35,48,255), 'edge': (68,121,133,255), 'edge_hi': (135,195,195,255),
            'body': (27,75,84,255), 'body_hi': (39,101,108,255), 'body_shadow': (12,48,59,255),
            'lid': (51,112,121,255), 'lid_hi': (104,171,174,255), 'dark': (8,28,39,255),
            'panel': (11,45,55,255), 'accent': (42,190,178,255), 'accent_hi': (121,255,225,255),
            'gold': (187,151,76,255), 'gold_hi': (239,206,117,255), 'metal': (142,166,170,255),
            'metal_dark': (54,75,85,255), 'glow': (77,245,217,255), 'white': (222,240,222,255)
        }
    else:
        c = {
            'outer': (22,24,27,255), 'edge': (84,88,91,255), 'edge_hi': (153,158,157,255),
            'body': (42,44,45,255), 'body_hi': (62,63,61,255), 'body_shadow': (17,18,20,255),
            'lid': (57,58,55,255), 'lid_hi': (118,116,105,255), 'dark': (12,13,15,255),
            'panel': (30,31,30,255), 'accent': (151,111,43,255), 'accent_hi': (229,186,91,255),
            'gold': (193,149,60,255), 'gold_hi': (255,216,120,255), 'metal': (158,162,158,255),
            'metal_dark': (67,69,68,255), 'glow': (226,178,78,255), 'white': (224,214,185,255)
        }

    def px(x,y,color): d.point((x,y), fill=color)
    def rect(box,color): d.rectangle(box, fill=color)
    def outline(box,color,width=1): d.rectangle(box, outline=color, width=width)
    def rivet(x,y):
        px(x,y,c['dark']); px(x+1,y,c['edge_hi']); px(x,y+1,c['metal_dark'])

    # FRONT FACE (0,0)-(28,28): raised lid band, reinforced shell, front latch plate.
    rect((0,0,27,27), c['outer'])
    rect((1,1,26,26), c['edge'])
    rect((2,2,25,25), c['body'])
    # Top lid section / seam.
    rect((2,2,25,7), c['lid'])
    rect((2,2,25,3), c['lid_hi'])
    rect((2,6,25,7), c['dark'])
    rect((4,4,23,5), c['metal_dark'])
    # Main front panel.
    rect((3,9,24,24), c['body_shadow'])
    rect((4,10,23,23), c['body_hi'])
    rect((5,11,22,22), c['panel'])
    # Reinforced side ribs on the face.
    rect((3,9,4,24), c['edge_hi']); rect((23,9,24,24), c['metal_dark'])
    # Central badge motif.
    rect((9,12,18,20), c['edge'])
    rect((10,13,17,19), c['body'])
    if kind == 'spatial':
        rect((11,14,16,18), c['accent'])
        rect((12,14,15,15), c['accent_hi'])
        rect((13,16,14,18), c['glow'])
        # Three stylised cartridges inside the badge.
        for bx in (7,12,17):
            rect((bx,17,bx+2,20), c['gold'])
            rect((bx,16,bx+2,17), c['gold_hi'])
    else:
        rect((11,14,16,18), c['gold'])
        rect((12,13,15,14), c['gold_hi'])
        rect((12,18,15,19), c['dark'])
        for bx in (7,12,17):
            rect((bx,16,bx+2,20), c['metal'])
            rect((bx,15,bx+2,16), c['gold_hi'])
    # Front clasp and serial strip.
    rect((11,7,16,10), c['metal_dark'])
    rect((12,7,15,9), c['gold'])
    rect((13,8,14,9), c['gold_hi'])
    rect((7,22,20,23), c['edge'])
    for bx in (8,10,12,14,16,18): px(bx,22,c['metal'])
    for p in ((2,2),(24,2),(2,24),(24,24),(6,8),(21,8)):
        rivet(*p)

    # BACK FACE (28,0)-(56,28).
    ox, oy = 28, 0
    rect((ox,oy,ox+27,oy+27), c['outer'])
    rect((ox+1,oy+1,ox+26,oy+26), c['edge'])
    rect((ox+2,oy+2,ox+25,oy+25), c['body'])
    rect((ox+2,oy+2,ox+25,oy+7), c['lid'])
    rect((ox+2,oy+6,ox+25,oy+7), c['dark'])
    for yy in (10,13,16,19,22):
        rect((ox+5,oy+yy,ox+22,oy+yy+1), c['body_shadow'])
        rect((ox+6,oy+yy,ox+21,oy+yy), c['body_hi'])
    for p in ((ox+2,oy+2),(ox+24,oy+2),(ox+2,oy+24),(ox+24,oy+24)):
        rivet(*p)

    # LEFT SIDE (0,28)-(24,56): ventilation grooves and side armour.
    ox, oy = 0, 28
    rect((ox,oy,ox+23,oy+27), c['outer'])
    rect((ox+1,oy+1,ox+22,oy+26), c['edge'])
    rect((ox+2,oy+2,ox+21,oy+25), c['body'])
    rect((ox+2,oy+2,ox+21,oy+7), c['lid'])
    rect((ox+2,oy+6,ox+21,oy+7), c['dark'])
    rect((ox+4,oy+10,ox+19,oy+23), c['body_shadow'])
    for yy in (12,15,18,21):
        rect((ox+5,oy+yy,ox+18,oy+yy+1), c['metal_dark'])
        rect((ox+6,oy+yy,ox+17,oy+yy), c['body_hi'])
    rect((ox+3,oy+9,ox+4,oy+24), c['gold'])
    rect((ox+19,oy+9,ox+20,oy+24), c['metal_dark'])
    for p in ((ox+2,oy+2),(ox+20,oy+2),(ox+2,oy+24),(ox+20,oy+24)):
        rivet(*p)

    # RIGHT SIDE (24,28)-(48,56): latch edge, side panel and vents.
    ox, oy = 24, 28
    rect((ox,oy,ox+23,oy+27), c['outer'])
    rect((ox+1,oy+1,ox+22,oy+26), c['edge'])
    rect((ox+2,oy+2,ox+21,oy+25), c['body'])
    rect((ox+2,oy+2,ox+21,oy+7), c['lid'])
    rect((ox+2,oy+6,ox+21,oy+7), c['dark'])
    rect((ox+4,oy+10,ox+19,oy+23), c['panel'])
    for xx in (ox+6,ox+9,ox+12,ox+15,ox+18):
        rect((xx,oy+11,xx+1,oy+22), c['body_hi'])
    rect((ox+3,oy+9,ox+4,oy+24), c['metal_dark'])
    rect((ox+19,oy+9,ox+20,oy+24), c['gold'])
    for p in ((ox+2,oy+2),(ox+20,oy+2),(ox+2,oy+24),(ox+20,oy+24)):
        rivet(*p)

    # TOP FACE (0,56)-(28,80), including lid rim and carry-handle base plate.
    ox, oy = 0, 56
    rect((ox,oy,ox+27,oy+23), c['outer'])
    rect((ox+1,oy+1,ox+26,oy+22), c['edge'])
    rect((ox+2,oy+2,ox+25,oy+21), c['lid'])
    rect((ox+3,oy+3,ox+24,oy+20), c['body_hi'])
    rect((ox+5,oy+5,ox+22,oy+18), c['panel'])
    rect((ox+7,oy+7,ox+20,oy+16), c['body'])
    # Top label plate.
    rect((ox+8,oy+8,ox+19,oy+15), c['metal_dark'])
    rect((ox+9,oy+9,ox+18,oy+14), c['body_shadow'])
    if kind == 'spatial':
        rect((ox+11,oy+10,ox+16,oy+13), c['accent'])
        px(ox+12,oy+11,c['accent_hi']); px(ox+15,oy+12,c['glow'])
    else:
        rect((ox+11,oy+10,ox+16,oy+13), c['gold'])
        px(ox+12,oy+11,c['gold_hi']); px(ox+15,oy+12,c['white'])
    for p in ((ox+2,oy+2),(ox+24,oy+2),(ox+2,oy+20),(ox+24,oy+20)):
        rivet(*p)

    # BOTTOM FACE (28,56)-(56,80).
    ox, oy = 28, 56
    rect((ox,oy,ox+27,oy+23), c['dark'])
    rect((ox+1,oy+1,ox+26,oy+22), c['metal_dark'])
    rect((ox+3,oy+3,ox+24,oy+20), c['body_shadow'])
    rect((ox+5,oy+5,ox+22,oy+18), c['outer'])
    for yy in (8,12,16):
        rect((ox+6,oy+yy,ox+21,oy+yy+1), c['metal_dark'])

    # Texture swatches used by the model's raised 3D metal components.
    # Four 16x16 solid swatches at x=64..127.
    swatches = [c['metal'], c['dark'], c['gold'], c['glow']]
    for si, col in enumerate(swatches):
        sx = 64 + si*16
        rect((sx,0,sx+15,15), col)
        # Tiny two-tone bevel at the upper/left edge creates subtle item-model highlights.
        rect((sx,0,sx+15,1), tuple(min(255,v+24) for v in col[:3])+(255,))
        rect((sx,0,sx+1,15), tuple(min(255,v+16) for v in col[:3])+(255,))
        rect((sx+14,1,sx+15,15), tuple(max(0,v-25) for v in col[:3])+(255,))
        rect((sx+1,14,sx+14,15), tuple(max(0,v-18) for v in col[:3])+(255,))

    return im

for kind, item_id in [('spatial', 'spatial_ammo_box'), ('netherite', 'netherite_ammo_box')]:
    atlas = make_atlas(kind)
    atlas.save(TEX_DIR / f'{item_id}.png')

    # Model uses real cuboid elements, metal corner guards, latch and a raised handle.
    front = {'texture':'#front','uv':[0,0,3.5,3.5]}
    back  = {'texture':'#back','uv':[3.5,0,7,3.5]}
    left  = {'texture':'#left','uv':[0,3.5,3,7]}
    right = {'texture':'#right','uv':[3,3.5,6,7]}
    top   = {'texture':'#top','uv':[0,7,3.5,10]}
    bottom= {'texture':'#bottom','uv':[3.5,7,7,10]}
    def solid(tex, uv=None):
        return {'texture':tex, 'uv': uv or [8,0,8.125,0.125]}
    def elem(frm, to, faces, name=None):
        dct = {'from':frm, 'to':to, 'faces':faces}
        if name: dct['__name'] = name
        return dct

    elements = [
        elem([1,1,2],[15,15,14],{
            'north':front, 'south':back, 'west':left, 'east':right, 'up':top, 'down':bottom
        }, 'main_shell'),
        # Overhanging raised lid, visibly separated from the lower ammunition body.
        elem([0.6,12.6,1.6],[15.4,15,14.4],{
            'north':solid('#trim',[8,0,8.125,0.125]),
            'south':solid('#dark',[10,0,10.125,0.125]),
            'west':solid('#trim',[8,0,8.125,0.125]),
            'east':solid('#dark',[10,0,10.125,0.125]),
            'up':{'texture':'#top','uv':[0,7,3.5,10]},
            'down':solid('#dark',[10,0,10.125,0.125])
        }, 'lid'),
        # Front vertical corner guards.
        elem([1.1,2,1.35],[2.1,12.8,2.05],{k:solid('#trim',[8,0,8.125,0.125]) for k in ['north','south','west','east','up','down']}, 'front_left_guard'),
        elem([13.9,2,1.35],[14.9,12.8,2.05],{k:solid('#trim',[8,0,8.125,0.125]) for k in ['north','south','west','east','up','down']}, 'front_right_guard'),
        # Lock plate and raised release button.
        elem([6.2,5.7,1.15],[9.8,9.3,2.25],{
            'north':solid('#accent',[12,0,12.125,0.125]),
            'south':solid('#dark',[10,0,10.125,0.125]),
            'west':solid('#trim',[8,0,8.125,0.125]), 'east':solid('#trim',[8,0,8.125,0.125]),
            'up':solid('#trim',[8,0,8.125,0.125]), 'down':solid('#dark',[10,0,10.125,0.125])
        }, 'front_latch'),
        elem([7.1,6.7,0.95],[8.9,8.3,1.25],{
            'north':solid('#glow',[14,0,14.125,0.125]),
            'south':solid('#dark',[10,0,10.125,0.125]),
            'west':solid('#trim',[8,0,8.125,0.125]), 'east':solid('#trim',[8,0,8.125,0.125]),
            'up':solid('#glow',[14,0,14.125,0.125]), 'down':solid('#dark',[10,0,10.125,0.125])
        }, 'latch_button'),
        # Raised carry handle: two side bars and two bridges, clearly 3D in GUI/hand views.
        elem([4.7,14.4,5.0],[6.0,16,11.0],{k:solid('#trim',[8,0,8.125,0.125]) for k in ['north','south','west','east','up','down']}, 'handle_left'),
        elem([10.0,14.4,5.0],[11.3,16,11.0],{k:solid('#trim',[8,0,8.125,0.125]) for k in ['north','south','west','east','up','down']}, 'handle_right'),
        elem([4.7,15.2,5.0],[11.3,16,6.2],{k:solid('#trim',[8,0,8.125,0.125]) for k in ['north','south','west','east','up','down']}, 'handle_front_bridge'),
        elem([4.7,15.2,9.8],[11.3,16,11.0],{k:solid('#trim',[8,0,8.125,0.125]) for k in ['north','south','west','east','up','down']}, 'handle_back_bridge'),
        # Rear lid hinges.
        elem([3.2,12.4,14.0],[5.4,14.7,15.0],{k:solid('#trim',[8,0,8.125,0.125]) for k in ['north','south','west','east','up','down']}, 'hinge_left'),
        elem([10.6,12.4,14.0],[12.8,14.7,15.0],{k:solid('#trim',[8,0,8.125,0.125]) for k in ['north','south','west','east','up','down']}, 'hinge_right')
    ]
    for e in elements:
        e.pop('__name', None)

    model = {
        'parent':'minecraft:block/block',
        'ambientocclusion': True,
        'gui_light':'front',
        'textures': {
            'particle': f'more_easier_tacz:item/{item_id}',
            'front': f'more_easier_tacz:item/{item_id}',
            'back': f'more_easier_tacz:item/{item_id}',
            'left': f'more_easier_tacz:item/{item_id}',
            'right': f'more_easier_tacz:item/{item_id}',
            'top': f'more_easier_tacz:item/{item_id}',
            'bottom': f'more_easier_tacz:item/{item_id}',
            'trim': f'more_easier_tacz:item/{item_id}',
            'dark': f'more_easier_tacz:item/{item_id}',
            'accent': f'more_easier_tacz:item/{item_id}',
            'glow': f'more_easier_tacz:item/{item_id}'
        },
        'elements': elements,
        'display': {
            'gui': {'rotation':[25,225,0], 'translation':[0,0,0], 'scale':[0.9,0.9,0.9]},
            'ground': {'rotation':[0,0,0], 'translation':[0,3,0], 'scale':[0.48,0.48,0.48]},
            'fixed': {'rotation':[0,180,0], 'translation':[0,0,0], 'scale':[0.85,0.85,0.85]},
            'thirdperson_righthand': {'rotation':[75,45,0], 'translation':[0,2.5,0], 'scale':[0.5,0.5,0.5]},
            'thirdperson_lefthand': {'rotation':[75,225,0], 'translation':[0,2.5,0], 'scale':[0.5,0.5,0.5]},
            'firstperson_righthand': {'rotation':[0,45,0], 'translation':[0,0,0], 'scale':[0.62,0.62,0.62]},
            'firstperson_lefthand': {'rotation':[0,225,0], 'translation':[0,0,0], 'scale':[0.62,0.62,0.62]}
        }
    }
    (MODEL_DIR / f'{item_id}.json').write_text(json.dumps(model, indent=2) + '\n')

print('Wrote 3D ammo box models and 128x128 UV atlases.')
