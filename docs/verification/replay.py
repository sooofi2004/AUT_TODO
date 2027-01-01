"""Replay pinned Git snapshots. Run with python3 replay.py REPO_DIR NEW_OUTPUT_DIR."""
from pathlib import Path
import datetime, hashlib, os, platform, shlex, shutil, subprocess as sp, sys, tempfile
repo = Path(sys.argv[1]).resolve()
source = Path(__file__).resolve().parent
out = Path(sys.argv[2]).resolve()
out.mkdir(exist_ok=False,parents=True)
revs={'initial':'93dfcca9bf360de106b994fd0e0819a1bf18e5b6',
      'layered':'2edc8292d6cb05236b5af13db97ce9cf15c8f1ae',
      'final':'f28930924d5cb47c1d197d602919210582d94249'}
env=dict(os.environ,TZ='UTC',JAVA_TOOL_OPTIONS='-Duser.language=en -Duser.country=US -Duser.timezone=UTC')
log=[datetime.datetime.now(datetime.timezone.utc).isoformat(),platform.system()+' '+platform.release()+' '+platform.machine(),
     'TZ=UTC JAVA_TOOL_OPTIONS='+env['JAVA_TOOL_OPTIONS'],'Clock.fixed 2028-02-28T12:00:00Z UTC',
     'All user data is synthetic. The .in files include test-only example strings for the in-memory accounts.']
def call(cmd,cwd,rawin=None,save=None,allowed=(0,)):
    p=sp.run(cmd,cwd=cwd,env=env,input=rawin,capture_output=True)
    log.append('$ '+shlex.join(cmd)+'\nexit_code='+str(p.returncode))
    if save:
        (out/save).write_bytes(p.stdout)
        log.append('stdout='+save+' bytes='+str(len(p.stdout))+' sha256='+hashlib.sha256(p.stdout).hexdigest())
    elif p.stdout:
        log.append(p.stdout.decode().rstrip())
    if p.stderr:log.append('stderr: '+p.stderr.decode().rstrip())
    if p.returncode not in allowed:raise SystemExit('\n'.join(log[-4:]))
    return p
call(['java','-version'],out)
for case in ['baseline','whitespace','digits']:
    shutil.copyfile(source/(case+'.in'),out/(case+'.in'))
shutil.copyfile(source/'FixedReplay.java',out/'FixedReplay.java')
for name,sha in revs.items():
    with tempfile.TemporaryDirectory() as tmp:
        d=Path(tmp)
        log.append('\nSnapshot '+name+' '+sha+' extracted into an empty directory.')
        with (d/'code.tar').open('wb') as f:
            sp.run(['git','-C',repo,'archive',sha],stdout=f,check=True)
        sp.run(['tar','-xf','code.tar'],cwd=d,check=True)
        shutil.copyfile(out/'FixedReplay.java',d/'FixedReplay.java')
        call(['sh','todo','test'],d,save=name+'.tests.txt')
        for case,locale in [('baseline','en-US'),('whitespace','en-US'),('digits','fa-IR')]:
            lang,reg=locale.split('-')
            log.append('stdin='+case+'.in')
            call(['java','-Dfile.encoding=UTF-8','-Duser.language='+lang,'-Duser.country='+reg,'-cp','build/todo.jar','FixedReplay.java'],d,
                 (out/(case+'.in')).read_bytes(),case+'-'+name+'.out')
for case in ['baseline','whitespace','digits']:
    for a,b in [('initial','layered'),('layered','final'),('initial','final')]:
        x=case+'-'+a+'.out'
        y=case+'-'+b+'.out'
        result=call(['cmp','-s',x,y],out,allowed=(0,1))
        expect=1 if case!='baseline' and b=='final' else 0
        if result.returncode!=expect:raise AssertionError((case,a,b))
        log.append('IDENTICAL' if result.returncode==0 else 'DIFFERENT')
        if result.returncode:
            call(['diff','-u','--label',x,'--label',y,x,y],out,save=case+'-'+a+'-'+b+'.diff',allowed=(1,))
assert 'نمونه | کم | 2028-02-29' in (out/'whitespace-final.out').read_text(encoding='utf-8')
assert 'جدید | زیاد | بدون مهلت' in (out/'whitespace-layered.out').read_text(encoding='utf-8')
assert '#1 | درس | باقی‌مانده = 1' in (out/'digits-final.out').read_text(encoding='utf-8')
assert '#۱ | درس | باقی‌مانده = ۱' in (out/'digits-layered.out').read_text(encoding='utf-8')
(out/'comparison.txt').write_text('\n'.join(log)+'\n',encoding='utf-8')
(out/'SHA256SUMS').write_text(''.join(hashlib.sha256(f.read_bytes()).hexdigest()+'  '+f.name+'\n' for f in sorted(out.iterdir()) if f.name!='SHA256SUMS'))
print('9 comparisons as expected. Files and trace written to',out)
