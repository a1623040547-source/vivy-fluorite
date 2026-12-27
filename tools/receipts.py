"""Fluorite handoffs. Preview on stdout; pass --inbox PATH/cycle-inbox to publish.
Use --task NAME to select a handoff, or --add TASK ROLE TITLE PATH RESULT
for a new dispatch. Use a new task ID for a correction. Dates default to
the latest evidence modification day on this machine, override for late entry.
"""
import argparse
from datetime import date
from hashlib import sha256
import json
import os
from pathlib import Path
import re
import tempfile

ROOT = Path(__file__).resolve().parents[1]
HANDOFFS = {
    'fluorite_design': ('design', '标识与启动视觉资源', 'design/identity'),
    'fluorite_arch': ('architecture', '宿主源码与外部导入差距', 'tasks/architecture.md'),
    'fluorite_product': ('product', '工程目标及操作路径', 'tasks/product.md'),
    'fluorite_ad': ('advertising', '主题文案与使用场景', 'tasks/copy.md'),
    'fluorite_module': ('build', '原生主题模块源码', 'application/skills/fluorite/native/FluoriteModule.kt'),
}
RESULTS = ('已有工件，未判验收', '实测通过', '实测失败', '退回', '阻塞')


def receipt(task, role, title, path, result, day):
    if not re.fullmatch(r'fluorite_[a-z0-9_-]{1,48}', task) or not re.fullmatch('[a-z]{2,20}', role):
        raise ValueError('expected fluorite_ task and team role ID')
    if result not in RESULTS or not re.fullmatch(r'[一-鿿A-Za-z0-9 ，、（）与]{1,56}', title.strip()):
        raise ValueError('use a short public work label and result from ' + str(RESULTS))
    relative = Path(path)
    if relative.is_absolute() or '..' in relative.parts or not relative.parts:
        raise ValueError('project-relative evidence required')
    item = ROOT / relative
    if item.resolve() != item:
        raise ValueError('symlink evidence not supported')
    files = sorted(item.rglob('*')) if item.is_dir() else [item]
    hashes = []
    latest = 0
    for file in files:
        name = file.relative_to(ROOT)
        if any(part.startswith('.') or part == '__pycache__' for part in name.parts):
            continue
        if file.is_symlink():
            raise ValueError('symlink in evidence')
        if file.is_dir():
            continue
        if not file.is_file() or not file.stat().st_size:
            raise ValueError(task + ': missing or empty evidence')
        latest = max(latest, file.stat().st_mtime)
        hashes.append([name.as_posix(), sha256(file.read_bytes()).hexdigest()])
    if not hashes:
        raise ValueError(task + ': no evidence files')
    digest = sha256(json.dumps(hashes, separators=(',', ':')).encode()).hexdigest() if item.is_dir() else hashes[0][1]
    # Only the curated public index uses paths. Additional inputs use content IDs.
    index = path if task in HANDOFFS else 'artifact'
    return dict(date=str(day or date.fromtimestamp(latest)), uid='Fluorite:' + task,
                role=role, scope='Fluorite', task=task, title=title.strip(), status=result,
                source=f'{index} ({len(hashes)}) sha256:{digest}')


def publish(folder, row):
    if folder.name != 'cycle-inbox':
        raise ValueError('expected cycle-inbox directory')
    folder.mkdir(mode=0o700, parents=True, exist_ok=True)
    target = folder / (row['task'] + '.json')
    with tempfile.NamedTemporaryFile(dir=folder, mode='w', encoding='utf8') as tmp:
        json.dump(row, tmp, ensure_ascii=False)
        tmp.flush()
        os.fsync(tmp.fileno())
        try:
            os.link(tmp.name, target)
        except FileExistsError:
            if target.is_symlink() or json.loads(target.read_text()) != row:
                raise ValueError(row['task'] + ': changed receipt, append a new task ID')


def main():
    parser = argparse.ArgumentParser(description=__doc__, epilog='Results: ' + ', '.join(RESULTS))
    parser.add_argument('--date', type=date.fromisoformat)
    parser.add_argument('--inbox', type=Path)
    parser.add_argument('--task', action='append', choices=HANDOFFS)
    parser.add_argument('--add', action='append', nargs=5, metavar=('TASK','ROLE','TITLE','PATH','RESULT'))
    args = parser.parse_args()
    jobs = args.task or ([] if args.add else list(HANDOFFS))
    if any(a[0] in HANDOFFS for a in args.add or []):
        parser.error('additional tasks require a fresh ID')
    rows = [receipt(t, *HANDOFFS[t], RESULTS[0], args.date) for t in jobs]
    rows.extend(receipt(*entry, args.date) for entry in args.add or [])
    if len({r['uid'] for r in rows}) != len(rows):
        parser.error('duplicate dispatch')
    if args.inbox:
        for row in rows:
            publish(args.inbox, row)
    print(json.dumps(rows, ensure_ascii=False, indent=2))


if __name__ == '__main__':
    main()
