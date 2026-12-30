"""Join the on-server inventory survey, generated data and survival graph.

python tools/usage_survey.py <survey-dir> <survival-routes.tsv> <mod.jar> <output-dir>
Survey inputs come from the disposable Survey77 server observer in the QA archive.
Never infer that a recipe-only item is obtainable or a conditional capability always enabled.
"""
from collections import Counter, defaultdict
import csv
import json
from pathlib import Path
import re
import sys
import zipfile


def rows(file):
    return [line.split('\t') for line in file.read_text(encoding='utf-8-sig').splitlines()]


def write(folder, name, columns, data):
    with (folder / (name + '.tsv')).open('w', encoding='utf-8-sig', newline='') as out:
        csv_out = csv.writer(out, delimiter='\t', lineterminator='\n')
        csv_out.writerow(columns.split())
        csv_out.writerows(data)
    print(name, len(data))


def joined(values):
    return ', '.join(sorted(set(values)))


def names(value):
    return re.findall(r'nucleolab:([a-z0-9_]+)', json.dumps(value))


def main(root, samples, routes, jar, out):
    out.mkdir(exist_ok=True, parents=True)
    reg = defaultdict(dict)
    for kind, key, *rest in rows(samples / 'catalog.tsv'):
        reg[kind][key] = rest
    print({k: len(v) for k, v in reg.items()})
    stations = {k: row for k, *row in rows(samples / 'matrix.tsv')}
    ports = {k: (menu, items) for k, menu, items in rows(samples / 'ports.tsv')}
    layout = {k: row for k, *row in rows(samples / 'layout.tsv')}
    source = {k: row for k, *row in rows(routes)[1:]}
    downstream, feed, parts, slots, products = (defaultdict(set) for _ in range(5))
    for key, (_, inputs) in source.items():
        for item in inputs.split():
            downstream[item].add(key)
    for station, (_, groups) in ports.items():
        for i, group in enumerate(groups.split('|'), 1):
            for item in group.split(','):
                if item:
                    slots[item].add(f'{station}[{i}]')
    processes = []
    with zipfile.ZipFile(jar) as z:
        lang = json.loads(z.read('assets/nucleolab/lang/zh_cn.json'))
        for filename in sorted(z.namelist()):
            if not filename.startswith('data/nucleolab/recipe/') or not filename.endswith('.json'):
                continue
            obj = json.loads(z.read(filename))
            token = filename.removeprefix('data/nucleolab/recipe/').removesuffix('.json')
            inputs = {k: v for k, v in obj.items() if k not in (
                'result', 'products', 'output', 'outputs', 'machine', 'neoforge:conditions', 'type')}
            for item in names(inputs):
                feed[item].add(token)
            if obj.get('type') == 'nucleolab:process':
                station = obj['machine'].split(':')[1]
                products[station].add(token)
                text = lambda x: json.dumps(x, ensure_ascii=False, separators=(',', ':')).replace('nucleolab:', '')
                processes.append([token, station, text(obj['inputs']), text(obj['products']), obj.get('ticks', 0),
                                  obj.get('fe', 0), obj.get('water', 0), obj.get('mode', 'direct'), obj.get('nuclide', '')])

    def label(key):
        return lang.get('item.nucleolab.' + key, lang.get('block.nucleolab.' + key, ''))

    def note(key):
        return lang.get('bench.nucleolab.station.' + key, '')

    plans = []
    halls = []
    for key, shelf, tier, size, mats in rows(samples / 'plans.tsv'):
        for item in re.findall(r'nucleolab:(\w+)=', mats):
            parts[item].add(key)
        title, dimensions, solid, empty, devices = layout[key]
        uses = [k + ' · ' + note(k) for k in re.findall(r'(\w+)=', devices) if note(k)]
        entry = [key, title, shelf, tier, size, dimensions, solid, empty, devices, ' / '.join(uses), mats]
        plans.append(entry)
        if shelf == 'HALL':
            halls.append(entry)
    header = '蓝图 英文名 分区 等级 材料总量 宽高深_布局 非空格 净空格 设备与接口 用途 材料明细'
    write(out, '蓝图', header, plans)
    write(out, '大型装置', header, halls)
    write(out, '工序', '配方 机台 输入 输出 刻 FE 水mB 模式 核素', processes)

    java = root / 'src/main/java/com/nucleolab'
    code = {f.relative_to(java).as_posix(): f.read_text(encoding='utf8') for f in java.rglob('*.java')}
    bindings = defaultdict(set)
    references = defaultdict(set)
    screens = []
    for path, text in code.items():
        if path.startswith(('data/', 'gametest/')) or path.endswith('Tests.java'):
            continue
        for name, key in re.findall(r'\b([A-Z][A-Z0-9_]+)\s*=\s*[\w.<>]*\(\s*"([a-z0-9_]+)"', text):
            bindings[key].add((Path(path).stem, name))
        if path.startswith('client/') and path.endswith('Screen.java'):
            hook = Path(path).stem + '::new'
            registration = [line.strip() for line in code['client/ClientEvents.java'].splitlines() if hook in line]
            screens.append([path, ' '.join(registration) or '独立打开或界面基类',
                            joined(re.findall(r'["]([a-z0-9_.]+\.nucleolab\.[a-z0-9_.]*)["]', text))])
        if path.startswith(('command/', 'client/', 'physics/')):
            continue
        for match in re.finditer(r'\b([A-Z][A-Z0-9_]+)\.(?:get|asItem|toStack)\(', text):
            references[match[1]].add(path)
    write(out, '界面', '实现 菜单绑定 本类直接文本键_线索', sorted(screens))

    def references_for(key):
        # Only accept a qualified match or the defining class / its static import.
        use = set()
        for owner, name in bindings[key]:
            for path in references[name]:
                body = code[path]
                if (Path(path).stem == owner or (owner + '.' + name + '.') in body or
                        re.search(r'import static [\w.]+\.' + owner + r'\.(?:\*|' + name + r');', body)):
                    use.add(path)
        return joined(use)

    blocks, instruments = [], []
    for key, row in sorted(reg['block'].items()):
        be, cap, card, lock, visitor, private = stations[key]
        menu, accepted = ports.get(key, ('', ''))
        cls = row[1] if len(row) > 1 else row[0]
        path = cls.removeprefix('com.nucleolab.').split('$')[0].replace('.', '/') + '.java'
        text = code.get(path, '')
        trace = joined(re.findall(r'\b(?:isLoaded|hasChunkAt|hasChunksAt|onChunkUnloaded|standby|asleep|isAreaLoaded|'
                                  r'Collective|GuideProgress|Archive|InstrumentService|CalibrationCertificateItem|Access)\b', text))
        result = [key, label(key), row[0], cls if be else '', note(key), card, lock, visitor, private,
                  cap, menu, accepted, joined(products[key]), trace, joined(parts[key]), references_for(key)]
        blocks.append(result)
        if be:
            instruments.append(result)
    header = '方块 名称 实现 方块实体 工序笔记 默认遥测 访客权限 访客遥测 私有权限和遮蔽 顶面能力 菜单 槽位候选_默认栈 工序 本类直接调用_线索 蓝图 引用_线索'
    write(out, '方块', header, blocks)
    write(out, '设备', header, instruments)

    review = {k: v for k, v in rows(root / 'tools/usage_notes.tsv')}
    items = []
    for key, (impl,) in sorted(reg['item'].items()):
        path, needs = source.get(key, ('未达', ''))
        reason = review.get(key) or note(key)
        if not reason:
            reason = ' / '.join(why for hits, why in [
                (feed[key], '工序或配方原料'), (slots[key], '设备槽位'),
                (parts[key], '建造物料'), (downstream[key], '可达图有后继')] if hits)
        items.append([key, label(key), path, needs, reason or '待人工确认', joined(downstream[key]),
                      joined(feed[key]), joined(slots[key]), joined(parts[key]), impl, references_for(key)])
    write(out, '物品', '物品 名称 来源 先决条件 用途 可达图后继 配方材料 槽位 蓝图 实现 代码引用_线索', items)
    print('未达', [i[0] for i in items if i[2] == '未达'])
    print('待确认', [i[0] for i in items if i[4] == '待人工确认'])
    print('遥测空白', [i[0] for i in instruments if i[5] == '-'])
    print('只读与私有', Counter((i[6], i[8].split('|')[0]) for i in instruments))
    print('设备无笔记', [i[0] for i in instruments if not i[4]])
    print('无设备提示的大厅', [i[0] for i in halls if not i[9]])


if __name__ == '__main__':
    main(Path(__file__).resolve().parents[1], *map(Path, sys.argv[1:]))
