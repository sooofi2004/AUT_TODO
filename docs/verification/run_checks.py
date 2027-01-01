"""Run one JDK / locale / timezone combination on a clean copy. Python 3.9+."""
import argparse, datetime, os, re, platform, shlex, shutil, subprocess as sp, tempfile
from pathlib import Path

SHA = 'f28930924d5cb47c1d197d602919210582d94249'
ROOT = Path(__file__).resolve().parents[2]

def run(lang, region, zone, expected_version, output):
    fields = ['source_commit=' + SHA, 'utc=' + datetime.datetime.now(datetime.timezone.utc).isoformat(),
              'system=' + platform.system() + ' ' + platform.release(), 'architecture=' + platform.machine(),
              'java_locale=' + lang + '_' + region, 'timezone=' + zone]
    env = dict(os.environ, TZ=zone, JAVA_TOOL_OPTIONS=f'-Duser.language={lang} -Duser.country={region} -Duser.timezone={zone}')
    fields.append('JAVA_TOOL_OPTIONS=' + env['JAVA_TOOL_OPTIONS'])
    fields.append('LC_ALL=' + env.get('LC_ALL', '') + ' LANG=' + env.get('LANG',''))
    with tempfile.TemporaryDirectory(prefix='todo-run-') as temp:
        d = Path(temp)
        shutil.copytree(ROOT/'src',d/'src')
        shutil.copyfile(ROOT/'todo',d/'todo')
        def call(cmd):
            p = sp.run(cmd, cwd=d, env=env, capture_output=True, text=True,encoding='utf-8')
            fields.extend(['', '$ ' + shlex.join(cmd), 'exit_code=' + str(p.returncode), '[stdout]',p.stdout,'[stderr]',p.stderr])
            output.write_text('\n'.join(fields)+'\n', encoding='utf-8')
            p.check_returncode()
            return p
        ver = call(['java','-version']).stderr
        if not re.search(r'version "'+str(expected_version)+r'(?:\.|")', ver):
            raise RuntimeError('Unexpected JDK')
        call(['sh','todo','build'])
        tests = call(['sh','todo','test']).stdout
        summary = [int(n) for n in re.findall(r'^(?:Total|Repository and CLI|Regression): (\d+) checks passed$',tests,re.M)]
        rows = [(int(a),int(b)) for a,b in re.findall(r'^US(\d+)\s+(\d+) checks\s+PASS$',tests,re.M)]
        if summary != [143,43,38] or len(rows) != 12 or sum(b for _,b in rows) != summary[0]:
            raise RuntimeError('Incomplete or changed suite. Review the raw output.')
        fields.append(f'passed={sum(summary)} failed=0 stories={len(rows)}')
        fields.append('The test runners abort on the first failed assertion. No failure was reported.')
        output.write_text('\n'.join(fields)+'\n',encoding='utf-8')
        print(output.name,fields[-2],flush=True)
if __name__=='__main__':
    parser=argparse.ArgumentParser()
    parser.add_argument('jdk',type=int)
    parser.add_argument('locale',choices=['fa_IR','ar_EG','en_US'])
    parser.add_argument('zone')
    parser.add_argument('log',type=Path)
    a=parser.parse_args()
    run(*a.locale.split('_'),a.zone,a.jdk,a.log)
