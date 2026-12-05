"""Generate recipes, advancements, loot, and variant data from stable registry paths."""
from pathlib import Path
import json

ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources'
ASSET, DATA = ROOT/'assets/helix', ROOT/'data/helix'
def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2)+'\n', encoding='utf8')
def hid(name):
    return 'helix:'+name
def trkey(s):
    return {'translate':s}

# Registry paths are independent of either language catalog.
machines = ('still','loom','scope','incubator','prism','vivarium','chamber_frame')
minerals = ('copper','emerald','diamond')
items = ('protein','dna','pool','cell','colony','ovum','pollen','embryo','decagem','hectagem',
         'diamond_genome','copper_genome','emerald_genome','charge_cell','sampler','field_notes',
         'echo_virus','calf_capsule','field_dna','crystal_roost',*(m+'_nectar_bucket' for m in minerals))
recipes={}
def shaped(out,pattern,key,n=1):
    recipes[out]={'type':'minecraft:crafting_shaped','category':'misc','pattern':pattern.split('/'),'key':key,'result':{'id':hid(out),'count':n}}
def shapeless(name,ingredients,out,count=1):
    recipes[name]={'type':'minecraft:crafting_shapeless','category':'misc','ingredients':ingredients,'result':{'id':out,'count':count}}
shaped('still',' G /ICI/BBB',{'G':'minecraft:glass_bottle','I':'minecraft:copper_ingot','C':'minecraft:cauldron','B':'minecraft:brick'})
shaped('loom','GCG/RIR/CCC',{'G':'minecraft:glass','C':'minecraft:copper_ingot','I':'minecraft:iron_block','R':'minecraft:redstone'})
shaped('scope',' GG/ I /CCC',{'G':'minecraft:glass','I':'minecraft:iron_ingot','C':'minecraft:copper_ingot'})
shaped('chamber_frame','CGC/G G/CGC',{'C':'minecraft:copper_ingot','G':'minecraft:glass'},4)
shaped('incubator','GIG/CLC/GIG',{'G':'minecraft:glass','I':'minecraft:iron_ingot','C':'minecraft:copper_block','L':hid('loom')})
shaped('prism',' A /GLG/CRC',{'A':'minecraft:amethyst_shard','G':'minecraft:glass','L':hid('scope'),'C':'minecraft:copper_ingot','R':'minecraft:redstone'})
shaped('vivarium','GGG/FLF/CCC',{'G':'minecraft:glass','F':hid('chamber_frame'),'L':hid('scope'),'C':'minecraft:copper_ingot'})
shaped('sampler',' GI/ SC/C  ',{'G':'minecraft:glass_bottle','I':'minecraft:iron_ingot','S':'minecraft:stick','C':'minecraft:copper_ingot'})
shapeless('charge_cell',['minecraft:copper_ingot','minecraft:redstone','minecraft:charcoal'],hid('charge_cell'),2)
shapeless('field_notes',['minecraft:book','minecraft:wheat_seeds'],hid('field_notes'))
for m in minerals:
    if m!='diamond':
        shapeless(m+'_genome',['minecraft:'+m+'_block',hid('protein'),hid('dna')],hid(m+'_genome'))
    shapeless(m+'_crystallization',[hid(m+'_nectar_bucket')],'minecraft:'+('copper_ingot' if m=='copper' else m))
def generate():
    english=json.loads((ASSET/'lang/en_us.json').read_text(encoding='utf8'))
    turkish=json.loads((ASSET/'lang/tr_tr.json').read_text(encoding='utf8'))
    if english.keys()!=turkish.keys():
        raise ValueError(f'Locale key mismatch: {english.keys() ^ turkish.keys()}')
    for key,value in english.items():
        if not value.strip() or not turkish[key].strip() or value.count('%s')!=turkish[key].count('%s'):
            raise ValueError(f'Invalid localized text for {key}')
    for prefix,paths in [('item',items),('block',machines),('cow_variant',minerals)]:
        for path in paths:
            if f'{prefix}.helix.{path}' not in english:
                raise ValueError(f'Missing English name for {prefix} {path}')
    for k,v in recipes.items(): write(DATA/'recipe'/f'{k}.json',v)
    rewards={'recipes':[hid(i) for i in recipes]}
    # Advancement path, parent and icon. Text lives in the resource pack.
    steps=[
        ('field_notes', None, 'field_notes'),
        ('read_atlas', 'field_notes', 'field_notes'),
        ('still', 'read_atlas', 'still'),
        ('protein', 'still', 'protein'),
        ('loom', 'protein', 'loom'),
        ('dna', 'loom', 'dna'),
        ('scope', 'dna', 'scope'),
        ('pool', 'dna', 'pool'),
        ('incubator', 'pool', 'incubator'),
        ('formed', 'incubator', 'chamber_frame'),
        ('cell', 'formed', 'cell'),
        ('colony', 'cell', 'colony'),
        ('vivarium', 'colony', 'vivarium'),
        ('echo_virus', 'cell', 'echo_virus'),
        ('sampler', 'colony', 'sampler'),
        ('embryo', 'sampler', 'embryo'),
        ('calf_capsule', 'embryo', 'calf_capsule'),
        ('birth', 'calf_capsule', 'calf_capsule'),
        ('diamond_nectar_bucket', 'birth', 'diamond_nectar_bucket'),
        ('crystal_roost', 'colony', 'crystal_roost'),
        ('crystal_harvest', 'crystal_roost', 'minecraft:amethyst_shard'),
        ('field_dna', 'loom', 'field_dna'),
        ('selected_seed', 'field_dna', 'agricraft:seed'),
    ]
    actions={'read_atlas','formed','birth','crystal_harvest'}
    for key,parent,icon in steps:
        icon=icon if ':' in icon else hid(icon)
        display={'icon':{'id':icon},'title':trkey('helix.step.'+key),'description':trkey('helix.milestone.'+key),
                 'frame':'challenge' if key in ('diamond_nectar_bucket','selected_seed','crystal_harvest') else 'task','announce_to_chat':key in ('colony','diamond_nectar_bucket')}
        item={'items':icon}
        if key=='selected_seed':
            item['predicates']={'minecraft:custom_data':'{helix_selected:1}'}
        criterion=({'act':{'trigger':'minecraft:impossible'}} if key in actions else
                   {'get':{'trigger':'minecraft:inventory_changed','conditions':{'items':[item]}}})
        d={'display':display,'criteria':criterion}
        if parent is None:
            display['background']='minecraft:gui/advancements/backgrounds/stone'
            d['rewards']=rewards
        else: d['parent']=hid('field/'+parent)
        if key in ('selected_seed','field_dna'):
            d['neoforge:conditions']=[{'type':'neoforge:mod_loaded','modid':'agricraft'}]
        write(DATA/'advancement/field'/f'{key}.json',d)
    for m in minerals:
        write(DATA/'cow_variant'/f'{m}.json',{'asset_id':hid('entity/cow/'+m),'baby_asset_id':hid('entity/cow/'+m+'_baby'),'spawn_conditions':[]})
    for m in machines:
        write(DATA/'loot_table/blocks'/f'{m}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':hid(m)}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
    write(ROOT/'data/minecraft/tags/block/mineable/pickaxe.json',{'replace':False,'values':[hid(k) for k in machines]})
if __name__=='__main__': generate()
