"""Run from the project root with Python 3.10+. No game or network access."""
import csv
import json
import math
import statistics
import sys
import zipfile
from pathlib import Path


def verify_jar(path):
    package = 'io/github/filipeleaalsilva/redlogicslim/'
    with zipfile.ZipFile(path) as jar:
        assert jar.testzip() is None
        entries = sorted(n for n in jar.namelist() if not n.endswith('/'))
        assert len(entries) == len(set(entries))
        meta, = json.loads(jar.read('mcmod.info'))
        assert meta['modid'] == 'redlogicslim' and meta['dependencies'] == []
        for name in ('NOTICE.md', 'LICENSE-ProjectRed.md'):
            assert jar.read(name) == Path(name).read_bytes()
        assert package + 'SignalCommand.class' in entries
        for name in entries:
            print(name)
            if name.endswith('.class'):
                assert name.startswith(package) and 'Test' not in name and 'Probe' not in name
                data = jar.read(name)
                assert int.from_bytes(data[6:8], 'big') == 69
                assert b'net/minecraft/util/ITickable' not in data
                if name.endswith('/SignalCommand.class'):
                    assert b'net/minecraft/client/' not in data
            else:
                assert not name.endswith(('.obj', '.jar')) and not name.startswith('assets/minecraft/')
        assert sum(n.endswith('.png') for n in entries) == 4


def summarize(rows):
    ms = sorted(int(r['elapsedNs']) / 1e6 for r in rows)
    print(f'n={len(ms)} mean={statistics.mean(ms):.6f} max={max(ms):.6f} '
          f'p95={ms[math.ceil(.95 * len(ms)) - 1]:.6f} over5={sum(t > 5 for t in ms)}')


if __name__ == '__main__':
    verify_jar(sys.argv[1])
    with open('docs/phase1-bench.csv', newline='') as f:
        samples = list(csv.DictReader(f))
    for case in ('line', 'ring', 'grid', 'lamps', 'stone'):
        rows = [r for r in samples if r['case'] == case]
        assert len(rows) == len({r['tick'] for r in rows}) == 40
        print(case, end=' ')
        summarize(rows)
        if case == 'lamps':
            for count in ('151', '150'):
                print('external=' + count, end=' ')
                summarize([r for r in rows if r['external'] == count])
